package ru.sonsofpervouralsk.item;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.food.FoodProperties;
import ru.sonsofpervouralsk.SonsOfPervouralsk;

public class ModItems {
	public static final Item LENIN_BUST = register("lenin_bust", new LeninBustItem(new Item.Properties().stacksTo(1)));
	public static final Item BEREZKA = register("berezka", new AlcoholItem(25, new Item.Properties().food(
			new FoodProperties.Builder().nutrition(1).saturationModifier(0.1f).alwaysEdible().build())));
	public static final Item MUSKAT = register("muskat", new AlcoholItem(18, new Item.Properties().food(
			new FoodProperties.Builder().nutrition(1).saturationModifier(0.1f).alwaysEdible().build())));
	public static final Item NASHE_PIVO = register("nashe_pivo", new AlcoholItem(10, new Item.Properties().food(
			new FoodProperties.Builder().nutrition(2).saturationModifier(0.3f).alwaysEdible().build())));
	public static final Item CIGARETTES = register("cigarettes", new CigaretteItem(new Item.Properties().stacksTo(16)));
	public static final Item CHIPS = register("chips", new ChipsItem(new Item.Properties().food(
			new FoodProperties.Builder().nutrition(3).saturationModifier(0.4f).build())));
	public static final Item COAL_SHARD = register("coal_shard", new Item(new Item.Properties()));
	public static final Item SHAKER = register("shaker", new ShakerItem(new Item.Properties().stacksTo(1)));
	public static final Item KRANSKY_DRINK = register("kransky_drink", new KranskyDrinkItem(new Item.Properties().stacksTo(4).food(
			new FoodProperties.Builder().nutrition(2).saturationModifier(0.2f).alwaysEdible().build())));
	public static final Item POEM = register("poem", new PoemItem(new Item.Properties().stacksTo(1)));

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM,
				Identifier.fromNamespaceAndPath(SonsOfPervouralsk.MOD_ID, name), item);
	}

	public static void register() {
	}
}
