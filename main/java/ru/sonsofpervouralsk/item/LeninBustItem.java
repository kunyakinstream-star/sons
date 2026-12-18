package ru.sonsofpervouralsk.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.sonsofpervouralsk.net.ModNetworking;
import ru.sonsofpervouralsk.state.GameStateManager;
import ru.sonsofpervouralsk.state.PlayerRole;

public class LeninBustItem extends Item {
	public LeninBustItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			PlayerRole role = GameStateManager.get(serverPlayer.getUUID()).role;
			if (role.isNone()) {
				ModNetworking.sendOpenRoles(serverPlayer);
			} else {
				serverPlayer.sendSystemMessage(
						net.minecraft.network.chat.Component.literal("Роль уже выбрана."), true);
			}
		}
		return InteractionResult.SUCCESS;
	}
}
