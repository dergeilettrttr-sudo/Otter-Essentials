package dev.otter.essentials.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class DesignScreen extends OtterScreen {
	public DesignScreen(Screen parent) {
		super(Component.literal("Design Presets"), parent);
		pw = 260;
		ph = 28 + 5 * 24 + 34;
	}

	@Override
	protected void build() {
		OtterConfig c = OtterConfig.get();
		int x = px + 10;
		int half = (pw - 20 - 4) / 2;
		for (int i = 0; i < Design.ALL.length; i++) {
			final int index = i;
			int bx = x + (i % 2) * (half + 4);
			int by = py + 28 + (i / 2) * 24;
			String label = (c.design == i ? "> " : "") + Design.ALL[i].name() + (c.design == i ? " <" : "");
			addRenderableWidget(Button.builder(Component.literal(label), b -> {
				c.design = index;
				c.save();
				rebuildWidgets();
			}).bounds(bx, by, half, 20).build());
		}
		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
				.bounds(x, py + ph - 28, pw - 20, 20).build());
	}
}
