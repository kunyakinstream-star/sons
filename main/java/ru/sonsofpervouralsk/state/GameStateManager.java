package ru.sonsofpervouralsk.state;

import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import ru.sonsofpervouralsk.block.ModBlocks;
import ru.sonsofpervouralsk.item.ModItems;
import ru.sonsofpervouralsk.net.ModNetworking;

import java.util.*;

public class GameStateManager {
	private static final Map<UUID, PlayerState> STATES = new HashMap<>();
	private static final Map<UUID, Integer> COAL_STAND_TICKS = new HashMap<>();
	private static final Map<ResourceKey<Level>, Set<BlockPos>> WATCHED_FURNACES = new HashMap<>();

	private static int syncTimer = 0;
	private static int coalSpawnTimer = 0;
	private static boolean gameOverTriggered = false;

	public static final int BLACKOUT_LENGTH_TICKS = 90 * 20; // полторы минуты
	public static final int GAME_OVER_SLEEP_TICKS = 10 * 20;

	public static void init() {
		// Только Иван может открывать печь
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (level.isClientSide()) return InteractionResult.PASS;
			if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResult.PASS;
			if (level.getBlockState(hitResult.getBlockPos()).getBlock() instanceof AbstractFurnaceBlock) {
				PlayerState state = get(serverPlayer.getUUID());
				if (state.role != PlayerRole.IVAN) {
					serverPlayer.sendSystemMessage(
							net.minecraft.network.chat.Component.literal(
									player.getRandom().nextBoolean() ? "Руки прочь!" : "Не трогать печь Ивана!"),
							true);
					return InteractionResult.FAIL;
				}
			}
			return InteractionResult.PASS;
		});
	}

	public static PlayerState get(UUID id) {
		return STATES.computeIfAbsent(id, PlayerState::new);
	}

	public static boolean isActive(MinecraftServer server) {
		List<ServerPlayer> players = server.getPlayerList().getPlayers();
		if (players.isEmpty()) return false;
		for (ServerPlayer p : players) {
			if (get(p.getUUID()).role.isNone()) return false;
		}
		return true;
	}

	public static void onPlayerJoin(ServerPlayer player) {
		PlayerState state = get(player.getUUID());
		if (state.role.isNone()) {
			ModNetworking.sendOpenRoles(player);
		}
	}

	public static void setRole(ServerPlayer player, PlayerRole role) {
		PlayerState state = get(player.getUUID());
		if (!state.role.isNone()) return; // роль выбирается один раз
		state.role = role;
		grantRoleItems(player, role);
	}

	private static void grantRoleItems(ServerPlayer player, PlayerRole role) {
		switch (role) {
			case KRUNCH -> give(player, new ItemStack(ModItems.SHAKER));
			case EGASH -> give(player, new ItemStack(ModItems.POEM));
			case GOSHAN -> {
				give(player, new ItemStack(ModItems.CIGARETTES, 2));
				give(player, new ItemStack(ModItems.CHIPS, 2));
			}
			default -> {}
		}
	}

	private static void give(ServerPlayer player, ItemStack stack) {
		if (!player.getInventory().add(stack)) {
			player.drop(stack, false);
		}
	}

	public static void addDrunkenness(ServerPlayer player, float amount) {
		PlayerState state = get(player.getUUID());
		if (state.blackoutTicks > 0) return;
		state.drunkenness = Math.min(100, state.drunkenness + amount);
		if (state.drunkenness >= 100) {
			state.blackoutTicks = BLACKOUT_LENGTH_TICKS;
			state.drunkenness = 100;
		}
	}

	public static void addPressure(ServerPlayer player, float amount) {
		PlayerState state = get(player.getUUID());
		state.pressure = Math.min(100, Math.max(0, state.pressure + amount));
	}

	public static void reduceDrunkenness(ServerPlayer player, float amount) {
		PlayerState state = get(player.getUUID());
		state.drunkenness = Math.max(0, state.drunkenness - amount);
	}

	public static void onAlcohol(ServerPlayer player, float amount) {
		addDrunkenness(player, amount);
		// лёгкий жар от алкоголя немного греет: давление чуть снижаем
		addPressure(player, -2);
	}

	public static void onSmoke(ServerPlayer player) {
		reduceDrunkenness(player, 15);
	}

	public static void onChips(ServerPlayer player) {
		reduceDrunkenness(player, 8);
		addPressure(player, -8);
	}

	public static void onKranskyDrink(ServerPlayer player) {
		get(player.getUUID()).drunkenness = 0;
	}

	public static void tryPoem(ServerPlayer player) {
		PlayerState state = get(player.getUUID());
		if (state.role != PlayerRole.EGASH || state.poemCooldown > 0) return;
		state.poemCooldown = 5 * 60 * 20; // раз в 5 минут
		for (ServerPlayer p : player.level().getServer().getPlayerList().getPlayers()) {
			PlayerState ps = get(p.getUUID());
			ps.pressure = 0;
			ps.drunkenness = Math.min(ps.drunkenness, 20);
			p.sendSystemMessage(net.minecraft.network.chat.Component.literal(
					"Егаш читает стих... Самочувствие восстановлено!"), true);
		}
	}

	public static void craftKransky(ServerPlayer player, List<String> ingredientIds) {
		PlayerState state = get(player.getUUID());
		if (state.role != PlayerRole.KRUNCH || state.shakerCooldown > 0) return;
		if (ingredientIds.size() != 3) return;
		Set<String> wanted = new HashSet<>(ingredientIds);
		// проверяем, что у игрока есть по одному каждому ингредиенту
		for (String id : wanted) {
			if (!consumeIngredient(player, id)) {
				// возвращаем уже изъятое — упрощённо: не возвращаем, крафт отменяется
				return;
			}
		}
		state.shakerCooldown = 200;
		give(player, new ItemStack(ModItems.KRANSKY_DRINK));
		player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
				"Кранский напиток готов!"), true);
	}

	private static boolean consumeIngredient(ServerPlayer player, String id) {
		for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
			ItemStack stack = player.getInventory().getItem(i);
			if (stack.isEmpty()) continue;
			if (stack.getItem().builtInRegistryHolder().key().identifier().toString().equals(id)
					|| stack.getItem().toString().equals(id)) {
				stack.shrink(1);
				return true;
			}
		}
		return false;
	}

	public static void tick(MinecraftServer server) {
		boolean active = isActive(server);
		if (active) {
			tickActive(server);
		}
		syncTimer++;
		if (syncTimer >= 10) {
			syncTimer = 0;
			syncAll(server);
		}
	}

	private static void tickActive(MinecraftServer server) {
		coalSpawnTimer++;

		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerState state = get(player.getUUID());
			ServerLevel level = player.level();

			// кулдауны
			if (state.poemCooldown > 0) state.poemCooldown--;
			if (state.shakerCooldown > 0) state.shakerCooldown--;
			if (state.blackoutTicks > 0) {
				state.blackoutTicks--;
				if (state.blackoutTicks == 0) {
					state.drunkenness = 60; // очнулся, но недовольный
				}
			}

			// таймер Гошана: раз в 2 минуты 2 сигареты и 2 чипса
			if (state.role == PlayerRole.GOSHAN) {
				state.goshanTimer--;
				if (state.goshanTimer <= 0) {
					state.goshanTimer = 2400;
					give(player, new ItemStack(ModItems.CIGARETTES, 2));
					give(player, new ItemStack(ModItems.CHIPS, 2));
					player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
							"Гошан достал сигареты и чипсы!"), true);
				}
			}

			// давление от печек
			tickPressure(player, state, level);

			// рвота при сильном опьянении
			if (state.drunkenness > 70 && state.blackoutTicks == 0) {
				state.vomitTimer--;
				if (state.vomitTimer <= 0) {
					state.vomitTimer = 400;
					player.playSound(SoundEvents.PLAYER_BURP, 1.0f, 0.7f);
					level.sendParticles(net.minecraft.core.particles.ParticleTypes.POOF,
							player.getX(), player.getY() + 1.1, player.getZ(),
							12, 0.25, 0.2, 0.25, 0.02);
					player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 200, 1));
				}
			}

			// эффекты опьянения (серверная часть)
			if (state.blackoutTicks > 0) {
				player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40, 0, true, false));
				player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 5, true, false));
			} else if (state.drunkenness > 15) {
				int amplifier = Math.min(4, (int) (state.drunkenness / 25));
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, amplifier, true, false));
				if (state.drunkenness > 50) {
					player.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 1, true, false));
				}
				// белочка: сильное двоение в глазах
				if (state.drunkenness > 85) {
					player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 4, true, false));
				}
			}
			// жар печи: головокружение при высоком давлении
			if (state.pressure > 60) {
				player.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 60, 1, true, false));
				player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0, true, false));
				if (state.pressure > 85) {
					player.addEffect(new MobEffectInstance(MobEffects.HUNGER, 60, 0, true, false));
				}
			}

			// смерть от перегрева
			if (state.pressure >= 100) {
				player.hurtServer(player.level(), player.damageSources().generic(), 1000);
				state.pressure = 40;
			}

			// подбор угольков только Иваном
			tickCoalPickup(player, state, level);

			// куча угля: смерть при наступании
			tickCoalPile(player, state, level);
		}

		// спавн угольков из горящих печей раз в 20 секунд
		if (coalSpawnTimer >= 400) {
			coalSpawnTimer = 0;
			spawnCoals(server);
		}
	}

	private static void tickPressure(ServerPlayer player, PlayerState state, ServerLevel level) {
		if (state.blackoutTicks > 0) return;
		BlockPos center = player.blockPosition();
		boolean nearLitFurnace = false;
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-4, -2, -4), center.offset(4, 2, 4))) {
			if (level.getBlockState(pos).getBlock() instanceof AbstractFurnaceBlock furnace) {
				if (level.getBlockState(pos).getValue(AbstractFurnaceBlock.LIT)) {
					double dist = Math.sqrt(pos.distSqr(center));
					if (dist <= 4.0) {
						nearLitFurnace = true;
						WATCHED_FURNACES.computeIfAbsent(level.dimension(), k -> new HashSet<>()).add(pos.immutable());
					} else if (dist <= 5.0) {
						// пограничная зона — не растёт и не падает
						nearLitFurnace = true;
					}
				} else {
					// печь погасла — если мы за ней следили, GAME OVER
					Set<BlockPos> watched = WATCHED_FURNACES.get(level.dimension());
					if (watched != null && watched.contains(pos)) {
						triggerGameOver(player.level().getServer());
						return;
					}
				}
			}
		}
		if (nearLitFurnace) {
			// ускоряющийся рост: ~3 минуты до полного заполнения
			float p = state.pressure / 100f;
			state.pressure = Math.min(100, state.pressure + 0.25f + 2.2f * p * p);
		} else {
			// отходим от печи — остываем
			state.pressure = Math.max(0, state.pressure - 0.15f);
		}
	}

	private static void triggerGameOver(MinecraftServer server) {
		if (gameOverTriggered) return;
		gameOverTriggered = true;
		for (ServerPlayer p : server.getPlayerList().getPlayers()) {
			PlayerState ps = get(p.getUUID());
			ps.blackoutTicks = GAME_OVER_SLEEP_TICKS;
			ps.drunkenness = 0;
			ps.pressure = 0;
		}
		ModNetworking.sendGameOver(server);
		WATCHED_FURNACES.clear();
		gameOverTriggered = false;
	}

	private static void spawnCoals(MinecraftServer server) {
		for (var entry : WATCHED_FURNACES.entrySet()) {
			ServerLevel level = server.getLevel(entry.getKey());
			if (level == null) continue;
			for (BlockPos pos : entry.getValue()) {
				if (level.getBlockState(pos).getBlock() instanceof AbstractFurnaceBlock
						&& level.getBlockState(pos).getValue(AbstractFurnaceBlock.LIT)) {
					ItemEntity entity = new ItemEntity(level,
							pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
							new ItemStack(ModItems.COAL_SHARD));
					entity.setDefaultPickUpDelay();
					level.addFreshEntity(entity);
				}
			}
		}
	}

	private static void tickCoalPickup(ServerPlayer player, PlayerState state, ServerLevel level) {
		if (state.role != PlayerRole.IVAN) return;
		AABB box = player.getBoundingBox().inflate(2.0);
		for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, box)) {
			if (entity.getItem().getItem() == ModItems.COAL_SHARD) {
				state.coalCount++;
				ItemStack stack = entity.getItem();
				stack.shrink(1);
				if (stack.isEmpty()) entity.discard();
				if (state.coalCount >= 10) {
					state.coalCount = 0;
					give(player, new ItemStack(ModBlocks.COAL_PILE_ITEM));
					player.sendSystemMessage(net.minecraft.network.chat.Component.literal(
							"Собрана Куча угля!"), true);
				}
			}
		}
	}

	private static void tickCoalPile(ServerPlayer player, PlayerState state, ServerLevel level) {
		BlockPos below = player.blockPosition().below();
		boolean onCoal = level.getBlockState(below).getBlock() == ModBlocks.COAL_PILE;
		UUID id = player.getUUID();
		if (onCoal) {
			int ticks = COAL_STAND_TICKS.merge(id, 1, Integer::sum);
			if (ticks >= 60) { // 3 секунды
				COAL_STAND_TICKS.remove(id);
				player.hurtServer(player.level(), player.damageSources().generic(), 1000);
			}
		} else {
			COAL_STAND_TICKS.remove(id);
		}
	}

	private static void syncAll(MinecraftServer server) {
		boolean active = isActive(server);
		for (ServerPlayer player : server.getPlayerList().getPlayers()) {
			PlayerState state = get(player.getUUID());
			ModNetworking.sendSync(player, state, active);
		}
	}
}
