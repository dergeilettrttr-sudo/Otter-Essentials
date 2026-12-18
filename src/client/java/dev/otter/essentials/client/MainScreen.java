package dev.otter.essentials.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MainScreen extends OtterScreen {
	public MainScreen(Screen parent) {
		super(Component.literal("0tt3r Essentials"), parent);
		pw = 260;
		ph = 214;
	}

	private static Component onOff(String label, boolean value) {
		return Component.literal(label + ": " + (value ? "ON" : "OFF"));
	}

	@Override
	protected void build() {
		OtterConfig c = OtterConfig.get();
		int x = px + 10;
		int w = pw - 20;
		int y = py + 28;

		addRenderableWidget(Button.builder(onOff("Mod enabled", c.enabled), b -> {
			c.enabled = !c.enabled;
			c.save();
			rebuildWidgets();
		}).bounds(x, y, w, 20).build());
		y += 24;

		addRenderableWidget(Button.builder(onOff("Drop Protection", c.dropProtection), b -> {
			c.dropProtection = !c.dropProtection;
			c.save();
			rebuildWidgets();
		}).bounds(x, y, w, 20).build());
		y += 24;

		String held = ItemUtil.heldId();
		boolean prot = held != null && c.protectedItems.contains(held);
		Button protect = Button.builder(Component.literal(held == null
				? "Protect held item (hold an item)"
				: (prot ? "Unprotect: " : "Protect: ") + ItemUtil.pretty(held)), b -> {
			if (prot) c.protectedItems.remove(held); else c.protectedItems.add(held);
			c.save();
			rebuildWidgets();
		}).bounds(x, y, w, 20).build();
		protect.active = held != null;
		addRenderableWidget(protect);
		y += 24;

		addRenderableWidget(Button.builder(onOff("Item Counter HUD", c.counterHud), b -> {
			c.counterHud = !c.counterHud;
			c.save();
			rebuildWidgets();
		}).bounds(x, y, w, 20).build());
		y += 24;

		boolean counted = held != null && c.countedItems.contains(held);
		Button count = Button.builder(Component.literal(held == null
				? "Count held item (hold an item)"
				: (counted ? "Stop counting: " : "Count: ") + ItemUtil.pretty(held)), b -> {
			if (counted) c.countedItems.remove(held); else c.countedItems.add(held);
			c.save();
			rebuildWidgets();
		}).bounds(x, y, w, 20).build();
		count.active = held != null;
		addRenderableWidget(count);
		y += 24;

		int half = (w - 4) / 2;
		addRenderableWidget(Button.builder(Component.literal("Inventory Save"),
				b -> minecraft.setScreen(new InventorySaveScreen(this))).bounds(x, y, half, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Design"),
				b -> minecraft.setScreen(new DesignScreen(this))).bounds(x + half + 4, y, half, 20).build());
		y += 28;

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(x, y, w, 20).build());
	}
}
