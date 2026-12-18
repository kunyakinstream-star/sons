package ru.sonsofpervouralsk.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.sonsofpervouralsk.net.payload.ShakerCraftPayload;

import java.util.ArrayList;
import java.util.List;

/** Интерфейс шейкера Кранча: три ингредиента на выбор. */
public class ShakerScreen extends Screen {
	private static final List<String> INGREDIENTS = List.of(
			"minecraft:apple", "minecraft:bread", "minecraft:cooked_beef", "minecraft:cooked_porkchop",
			"minecraft:cookie", "minecraft:melon_slice", "minecraft:carrot", "minecraft:potato",
			"minecraft:baked_potato", "minecraft:beetroot", "minecraft:sweet_berries",
			"minecraft:honey_bottle", "minecraft:mushroom_stew", "minecraft:dried_kelp",
			"minecraft:rotten_flesh", "minecraft:spider_eye",
			"sons_of_pervouralsk:berezka", "sons_of_pervouralsk:muskat", "sons_of_pervouralsk:nashe_pivo");

	private final int[] chosen = {0, 1, 2};

	public ShakerScreen() {
		super(Component.literal("Барный шейкер"));
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int top = this.height / 2 - 40;
		int btnW = 140;

		for (int i = 0; i < 3; i++) {
			final int slot = i;
			addRenderableWidget(Button.builder(Component.literal(nameOf(chosen[i])),
					b -> {
						chosen[slot] = (chosen[slot] + 1) % INGREDIENTS.size();
						b.setMessage(Component.literal(nameOf(chosen[slot])));
					})
					.bounds(centerX - btnW / 2, top + i * 26, btnW, 22).build());
		}

		addRenderableWidget(Button.builder(Component.literal("Смешать!"),
				b -> {
					List<String> list = new ArrayList<>();
					for (int i = 0; i < 3; i++) list.add(INGREDIENTS.get(chosen[i]));
					ClientPlayNetworking.send(new ShakerCraftPayload(list));
					this.onClose();
				})
				.bounds(centerX - btnW / 2, top + 3 * 26 + 8, btnW, 22).build());
	}

	private static String nameOf(int index) {
		String id = INGREDIENTS.get(index);
		return id.substring(id.indexOf(':') + 1).replace('_', ' ');
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, this.width, this.height, 0xC0080C10);
		int x0 = this.width / 2 - 110;
		int y0 = this.height / 2 - 70;
		int x1 = this.width / 2 + 110;
		int y1 = this.height / 2 + 70;

		g.fill(x0 - 4, y0 - 4, x1 + 4, y1 + 4, 0xFF1E2428);
		g.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0xFFB8C4CC);
		g.fill(x0, y0, x1, y1, 0xFF39434A);

		Component title = Component.literal("БАРНЫЙ ШЕЙКЕР КРАНЧА");
		Component hint = Component.literal("Кликай по слотам — меняй ингредиенты");
		g.text(this.font, title, this.width / 2 - this.font.width(title) / 2, y0 + 10, 0xFFE8E0C8);
		g.text(this.font, hint, this.width / 2 - this.font.width(hint) / 2, y0 + 24, 0xFFA8B4BA);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
