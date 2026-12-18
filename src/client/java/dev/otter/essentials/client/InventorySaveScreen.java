package dev.otter.essentials.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class InventorySaveScreen extends OtterScreen {
	private EditBox nameBox;
	private String selected;
	private String typedName;

	public InventorySaveScreen(Screen parent) {
		super(Component.literal("Inventory Save"), parent);
		pw = 310;
		ph = 236;
	}

	@Override
	protected void build() {
		OtterConfig c = OtterConfig.get();
		int x = px + 10;

		nameBox = new EditBox(font, x, py + 26, 200, 20, Component.literal("Name"));
		nameBox.setMaxLength(24);
		nameBox.setValue(typedName != null ? typedName : "Snapshot " + (c.snapshots.size() + 1));
		addRenderableWidget(nameBox);

		addRenderableWidget(Button.builder(Component.literal("Save"), b -> {
			if (minecraft.player == null) return;
			String name = nameBox.getValue().trim();
			if (name.isEmpty()) return;
			c.snapshots.put(name, snapshot(minecraft.player.getInventory()));
			c.save();
			selected = name;
			typedName = null;
			rebuildWidgets();
		}).bounds(x + 204, py + 26, pw - 20 - 204, 20).build());

		int row = 0;
		for (String name : new ArrayList<>(c.snapshots.keySet())) {
			if (row >= 6) break;
			String label = (name.equals(selected) ? "> " : "") + name;
			addRenderableWidget(Button.builder(Component.literal(label), b -> {
				selected = name;
				typedName = nameBox.getValue();
				rebuildWidgets();
			}).bounds(x, py + 52 + row * 22, 130, 20).build());
			row++;
		}

		int by = py + ph - 28;
		int third = (pw - 20 - 8) / 3;
		Button delete = Button.builder(Component.literal("Delete"), b -> {
			if (selected != null) {
				c.snapshots.remove(selected);
				c.save();
				selected = null;
				rebuildWidgets();
			}
		}).bounds(x, by, third, 20).build();
		delete.active = selected != null && c.snapshots.containsKey(selected);
		addRenderableWidget(delete);

		Button copy = Button.builder(Component.literal("Export (Copy)"), b -> {
			List<String> lines = c.snapshots.get(selected);
			if (lines != null) {
				minecraft.keyboardHandler.setClipboard(selected + "\n" + String.join("\n", lines));
			}
		}).bounds(x + third + 4, by, third, 20).build();
		copy.active = selected != null && c.snapshots.containsKey(selected);
		addRenderableWidget(copy);

		addRenderableWidget(Button.builder(Component.literal("Back"), b -> onClose())
				.bounds(x + 2 * (third + 4), by, third, 20).build());
	}

	private static List<String> snapshot(Inventory inv) {
		List<String> lines = new ArrayList<>();
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty()) {
				lines.add(s.getHoverName().getString() + " x" + s.getCount());
			}
		}
		return lines;
	}

	@Override
	protected void extra(GuiGraphics g, int mouseX, int mouseY) {
		OtterConfig c = OtterConfig.get();
		int tx = px + 148;
		int ty = py + 54;
		if (selected == null || !c.snapshots.containsKey(selected)) {
			g.drawString(font, "Select a snapshot", tx, ty, 0xFFB0B0B0);
			return;
		}
		List<String> lines = c.snapshots.get(selected);
		g.drawString(font, selected + " (" + lines.size() + " stacks)", tx, ty, Design.current().accent());
		for (int i = 0; i < lines.size() && i < 11; i++) {
			g.drawString(font, lines.get(i), tx, ty + 12 + i * 10, 0xFFE0E0E0);
		}
		if (lines.size() > 11) {
			g.drawString(font, "... +" + (lines.size() - 11) + " more (Export)", tx, ty + 12 + 11 * 10, 0xFFB0B0B0);
		}
	}
}
