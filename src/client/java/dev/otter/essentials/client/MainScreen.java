package dev.otter.essentials.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/** Hauptmenü als Kachel-Raster (4 Spalten) mit Leiste unten. */
public class MainScreen extends OtterScreen {
	private record Tile(Button button, String title, String sub, ItemStack icon, boolean active, boolean dot) {}

	private final List<Tile> tiles = new ArrayList<>();

	public MainScreen(Screen parent) {
		super(Component.literal("0tt3r Essentials"), parent);
	}

	@Override
	protected void init() {
		pw = Math.min(430, width - 20);
		ph = 28 + 2 * 56 + 6 + 14 + 20 + 12;
		super.init();
	}

	private void addTile(int col, int row, int tw, String title, String sub, Item icon,
						 boolean active, boolean dot, Runnable action) {
		int gap = 6;
		int th = 56;
		Button b = Button.builder(Component.empty(), btn -> action.run())
				.bounds(px + 10 + col * (tw + gap), py + 28 + row * (th + gap), tw, th).build();
		b.active = active;
		addRenderableWidget(b);
		tiles.add(new Tile(b, title, sub, new ItemStack(icon), active, dot));
	}

	private void cycleDesign(int dir) {
		OtterConfig c = OtterConfig.get();
		c.design = Math.floorMod(c.design + dir, Design.ALL.length);
		c.save();
		rebuildWidgets();
	}

	@Override
	protected void build() {
		tiles.clear();
		OtterConfig c = OtterConfig.get();
		int gap = 6;
		int tw = (pw - 20 - 3 * gap) / 4;

		addTile(0, 0, tw, "Drop Protection", "Protect items", Items.TOTEM_OF_UNDYING, true, c.dropProtection,
				() -> minecraft.setScreen(new ItemListScreen(this, "Drop Protection", "Drop Protection",
						() -> c.dropProtection, v -> c.dropProtection = v, c.protectedItems)));
		addTile(1, 0, tw, "Item Counter", "Count items", Items.ENDER_PEARL, true, c.counterHud,
				() -> minecraft.setScreen(new ItemListScreen(this, "Item Counter", "Item Counter HUD",
						() -> c.counterHud, v -> c.counterHud = v, c.countedItems)));
		addTile(2, 0, tw, "Inventory Save", "Save snapshots", Items.CHEST, true, true,
				() -> minecraft.setScreen(new InventorySaveScreen(this)));
		addTile(3, 0, tw, "Design", "Looks & colors", Items.PAINTING, true, true,
				() -> minecraft.setScreen(new DesignScreen(this)));

		addTile(0, 1, tw, "Handheld", "Coming soon", Items.DIAMOND_SWORD, false, false, () -> {});
		addTile(1, 1, tw, "Drop Scale", "Coming soon", Items.SPYGLASS, false, false, () -> {});
		addTile(2, 1, tw, "Totem Pop", "Coming soon", Items.GOLDEN_APPLE, false, false, () -> {});
		addTile(3, 1, tw, "Effects", "Coming soon", Items.FIREWORK_ROCKET, false, false, () -> {});

		int by = py + ph - 32;
		int x = px + 10;
		int third = (pw - 20 - 8) / 3;
		addRenderableWidget(Button.builder(Component.literal("<"), b -> cycleDesign(-1))
				.bounds(x, by, 20, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Design: " + Design.current().name()), b -> cycleDesign(1))
				.bounds(x + 22, by, third - 44, 20).build());
		addRenderableWidget(Button.builder(Component.literal(">"), b -> cycleDesign(1))
				.bounds(x + third - 20, by, 20, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Mod enabled: " + (c.enabled ? "ON" : "OFF")), b -> {
			c.enabled = !c.enabled;
			c.save();
			rebuildWidgets();
		}).bounds(x + third + 4, by, third, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Close"), b -> onClose())
				.bounds(x + 2 * (third + 4), by, third, 20).build());
	}

	private static int mix(int a, int b, float t) {
		int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
		int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
		int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
		return 0xFF000000 | (r << 16) | (g << 8) | bl;
	}

	/** Zeichnet die Kacheln über die (unsichtbar gemeinten) Buttons. */
	@Override
	protected void extra(GuiGraphics g, int mouseX, int mouseY) {
		Design d = Design.current();
		for (Tile t : tiles) {
			Button b = t.button();
			int x = b.getX();
			int y = b.getY();
			int w = b.getWidth();
			int h = b.getHeight();
			boolean hover = t.active() && b.isHoveredOrFocused();

			int base = t.active() ? mix(d.top(), d.accent(), hover ? 0.30f : 0.16f)
					: mix(d.top(), 0xFF808080, 0.10f);
			int border = t.active() ? d.accent() : 0xFF555566;
			g.fill(x, y, x + w, y + h, base);
			g.fill(x, y, x + w, y + 1, border);
			g.fill(x, y + h - 1, x + w, y + h, border);
			g.fill(x, y, x + 1, y + h, border);
			g.fill(x + w - 1, y, x + w, y + h, border);

			g.renderItem(t.icon(), x + (w - 16) / 2, y + 8);

			String title = font.plainSubstrByWidth(t.title(), w - 6);
			String sub = font.plainSubstrByWidth(t.sub(), w - 6);
			g.drawString(font, title, x + (w - font.width(title)) / 2, y + 28, t.active() ? 0xFFFFFFFF : 0xFF909090);
			g.drawString(font, sub, x + (w - font.width(sub)) / 2, y + 40, 0xFFA8A8B8);

			int dot = !t.active() ? 0xFF666666 : (t.dot() ? 0xFF55FF55 : 0xFFFF5555);
			g.fill(x + w - 7, y + h - 7, x + w - 4, y + h - 4, dot);
		}
	}
}
