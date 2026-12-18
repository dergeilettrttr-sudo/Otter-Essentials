package dev.otter.essentials.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Basis für alle Menüs: zeichnet das gewählte Design und ein Panel. */
public abstract class OtterScreen extends Screen {
	protected final Screen parent;
	protected int pw = 260;
	protected int ph = 200;
	protected int px;
	protected int py;

	protected OtterScreen(Component title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	@Override
	protected void init() {
		px = (width - pw) / 2;
		py = (height - ph) / 2;
		build();
	}

	protected abstract void build();

	protected void extra(GuiGraphics g, int mouseX, int mouseY) {}

	@Override
	public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		Design.paintBackground(g, width, height);
		Design.paintPanel(g, px, py, pw, ph);
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		super.render(g, mouseX, mouseY, partialTick);
		g.drawCenteredString(font, title, width / 2, py + 9, Design.current().accent());
		extra(g, mouseX, mouseY);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}
}
