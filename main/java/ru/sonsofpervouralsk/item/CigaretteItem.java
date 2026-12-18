package ru.sonsofpervouralsk.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import ru.sonsofpervouralsk.state.GameStateManager;
import ru.sonsofpervouralsk.net.ModNetworking;

public class CigaretteItem extends Item {
	public CigaretteItem(Properties properties) {
		super(properties);
	}

	@Override
	public net.minecraft.world.InteractionResult use(Level level, Player player, net.minecraft.world.InteractionHand hand) {
		player.startUsingItem(hand);
		return net.minecraft.world.InteractionResult.CONSUME;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (entity instanceof ServerPlayer player) {
			GameStateManager.onSmoke(player);
			stack.shrink(1);
			ModNetworking.sendGlitch(player);
		}
		return stack;
	}

	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity) {
		return 60; // 3 секунды "затяжки"
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.BOW; // дымная анимация затяжки
	}

}
