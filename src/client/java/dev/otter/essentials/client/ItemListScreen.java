package dev.otter.essentials.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Untermenü mit An/Aus-Schalter und einer Item-Liste (Drop Protection, Item Counter). */
public class ItemListScreen extends OtterScreen {
	private static final int ROWS = 5;

	private final String label;
	private final BooleanSupplier enabled;
	private final Consumer<Boolean> setEnabled;
	private final Set<String> items;

	public ItemListScreen(Screen parent, String title, String label, BooleanSupplier enabled,
						  Consumer<Boolean> setEnabled, Set<String> items) {
		super(Component.literal(title), parent);
		this.label = label;
		this.enabled = enabled;
		this.setEnabled = setEnabled;
		this.items = items;
		pw = 260;
		ph = 90 + ROWS * 22 + 34;
	}

	@Override
	protected void build() {
		OtterConfig c = OtterConfig.get();
		int x = px + 10;
		int w = pw - 20;

		addRenderableWidget(Button.builder(Component.literal(label + ": " + (enabled.getAsBoolean() ? "ON" : "OFF")), b -> {
			setEnabled.accept(!enabled.getAsBoolean());
			c.save();
			rebuildWidgets();
		}).bounds(x, py + 28, w, 20).build());

		String held = ItemUtil.heldId();
		boolean in = held != null && items.contains(held);
		Button add = Button.builder(Component.literal(held == null
				? "Add held item (hold an item)"
				: (in ? "Remove held: " : "Add held: ") + ItemUtil.pretty(held)), b -> {
			if (in) items.remove(held); else items.add(held);
			c.save();
			rebuildWidgets();
		}).bounds(x, py + 52, w, 20).build();
		add.active = held != null;
		addRenderableWidget(add);

		List<String> list = new ArrayList<>(items);
		for (int i = 0; i < list.size() && i < ROWS; i++) {
			String id = list.get(i);
			addRenderableWidget(Button.builder(Component.literal("Remove: " + ItemUtil.pretty(id)), b -> {
				items.remove(id);
				c.save();
				rebuildWidgets();
			}).bounds(x, py + 90 + i * 22, w, 20).build());
		}

		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
				.bounds(x, py + ph - 28, w, 20).build());
	}

	@Override
	protected void extra(GuiGraphics g, int mouseX, int mouseY) {
		int x = px + 10;
		g.drawString(font, "Tracked items (click to remove):", x, py + 78, Design.current().accent());
		if (items.isEmpty()) {
			g.drawString(font, "none yet", x, py + 94, 0xFFB0B0B0);
		} else if (items.size() > ROWS) {
			g.drawString(font, "+" + (items.size() - ROWS) + " more", x, py + 90 + ROWS * 22, 0xFFB0B0B0);
		}
	}
}
