package ru.sonsofpervouralsk.item;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import ru.sonsofpervouralsk.state.GameStateManager;

public class AlcoholItem extends Item {
	private final float alcohol;

	public AlcoholItem(float alcohol, Properties properties) {
		super(properties);
		this.alcohol = alcohol;
	}

	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
		if (entity instanceof ServerPlayer player) {
			GameStateManager.onAlcohol(player, alcohol);
		}
		return super.finishUsingItem(stack, level, entity);
	}

	@Override
	public ItemUseAnimation getUseAnimation(ItemStack stack) {
		return ItemUseAnimation.DRINK;
	}

}
