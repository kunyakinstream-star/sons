package ru.sonsofpervouralsk.block;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import ru.sonsofpervouralsk.SonsOfPervouralsk;

public class ModBlocks {
	public static final Block COAL_PILE = Registry.register(BuiltInRegistries.BLOCK,
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "coal_pile"),
			new CoalPileBlock(BlockBehaviour.Properties.of()
					.strength(0.5f)
					.sound(SoundType.SAND)
					.noOcclusion()));

	public static final Item COAL_PILE_ITEM = Registry.register(BuiltInRegistries.ITEM,
			Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, "coal_pile"),
			new BlockItem(COAL_PILE, new Item.Properties()));

	public static void register() {
	}
}
