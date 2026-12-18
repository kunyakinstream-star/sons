package ru.sonsofpervouralsk.client;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ru.sonsofpervouralsk.net.payload.SelectRolePayload;
import ru.sonsofpervouralsk.state.PlayerRole;

/** Экран выбора роли — древнерусский деревенский стиль. */
public class RoleSelectionScreen extends Screen {
	public RoleSelectionScreen() {
		super(Component.literal("Выбор роли"));
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int top = this.height / 2 - 60;
		int btnW = 180;
		int btnH = 24;

		addRenderableWidget(Button.builder(Component.literal("Иван — хозяин печи"),
				b -> choose(PlayerRole.IVAN))
				.bounds(centerX - btnW / 2, top, btnW, btnH).build());
		addRenderableWidget(Button.builder(Component.literal("Кранч — бармен"),
				b -> choose(PlayerRole.KRUNCH))
				.bounds(centerX - btnW / 2, top + 32, btnW, btnH).build());
		addRenderableWidget(Button.builder(Component.literal("Гошан — снабженец"),
				b -> choose(PlayerRole.GOSHAN))
				.bounds(centerX - btnW / 2, top + 64, btnW, btnH).build());
		addRenderableWidget(Button.builder(Component.literal("Егаш — поэт"),
				b -> choose(PlayerRole.EGASH))
				.bounds(centerX - btnW / 2, top + 96, btnW, btnH).build());
	}

	private void choose(PlayerRole role) {
		ClientPlayNetworking.send(new SelectRolePayload(role));
		this.onClose();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
		g.fill(0, 0, this.width, this.height, 0xC0100C08);

		int x0 = this.width / 2 - 120;
		int y0 = this.height / 2 - 95;
		int x1 = this.width / 2 + 120;
		int y1 = this.height / 2 + 100;

		// деревянная доска: тёмный фон, светлая резная кайма
		g.fill(x0 - 4, y0 - 4, x1 + 4, y1 + 4, 0xFF2B1A0D);
		g.fill(x0 - 2, y0 - 2, x1 + 2, y1 + 2, 0xFFC9A876);
		g.fill(x0, y0, x1, y1, 0xFF4A2C14);
		// простая "резьба": зубцы по краю
		for (int x = x0; x < x1; x += 8) {
			g.fill(x, y0, x + 3, y0 + 3, 0xFFC9A876);
			g.fill(x, y1 - 3, x + 3, y1, 0xFFC9A876);
		}

		drawCentered(g, Component.literal("СЫНОВЬЯ ПЕРВОУРАЛЬСКА"), this.width / 2, y0 + 12, 0xFFE8C87A);
		drawCentered(g, Component.literal("Избери свою долю, мужик"), this.width / 2, y0 + 26, 0xFFD8C8A8);
	}

	private void drawCentered(GuiGraphicsExtractor g, Component text, int centerX, int y, int color) {
		g.text(this.font, text, centerX - this.font.width(text) / 2, y, color);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
