package ru.sonsofpervouralsk.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import ru.sonsofpervouralsk.net.ModNetworking;

public class ShakerItem extends Item {
	public ShakerItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
		if (player instanceof ServerPlayer serverPlayer) {
			ModNetworking.sendOpenShaker(serverPlayer);
		}
		return InteractionResult.SUCCESS;
	}
}
