package ru.sonsofpervouralsk.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.sonsofpervouralsk.state.GameStateManager;

public class PoemItem extends Item {
	public PoemItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			GameStateManager.tryPoem(serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}
}
