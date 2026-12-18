package dev.otter.essentials.client;

import net.minecraft.client.gui.GuiGraphics;

/** Design-Presets: Farben plus ein kleiner Partikel-Effekt im Hintergrund. */
public record Design(String name, int top, int bottom, int panel, int accent, int particle, int mode) {
	// mode: 0 keine, 1 fallend (Schnee/Sakura), 2 aufsteigend (Wasser/Feuer),
	//       3 funkelnd (Sterne), 4 schwebend (Glühwürmchen/Aurora), 5 funkelnd + Blitze
	public static final Design[] ALL = {
			new Design("Liquid Glass", 0xFF3B2A6B, 0xFF120A2A, 0x55FFFFFF, 0xFFC8A2FF, 0xAAFFFFFF, 3),
			new Design("Vanilla", 0xC0101010, 0xD0101010, 0xAA000000, 0xFFFFFFFF, 0x00FFFFFF, 0),
			new Design("Fireflies", 0xFF0B1A12, 0xFF020805, 0x88102A1A, 0xFFB6FF5A, 0xFFD9FF66, 4),
			new Design("Snowy", 0xFF1E2A44, 0xFF0B1220, 0x88203050, 0xFFDFF3FF, 0xFFFFFFFF, 1),
			new Design("Water", 0xFF0E5A8A, 0xFF031A33, 0x88104A70, 0xFF7FDBFF, 0xAABFE9FF, 2),
			new Design("Starlight", 0xFF0A0A1F, 0xFF000000, 0x880A0A2A, 0xFFFFE08A, 0xFFFFFFFF, 3),
			new Design("Aurora", 0xFF0B3D3A, 0xFF2A0B4A, 0x88103040, 0xFF7CFFC4, 0xAAA8FFE0, 4),
			new Design("Lightning", 0xFF1A1A2E, 0xFF05050C, 0x88181830, 0xFFFFF27A, 0xFFFFF7B0, 5),
			new Design("Fire", 0xFF3A0A00, 0xFF120200, 0x88401200, 0xFFFF8C1A, 0xFFFF6A00, 2),
			new Design("Sakura", 0xFF3A1730, 0xFF140814, 0x88381830, 0xFFFFB7D5, 0xFFFFC0DD, 1),
	};

	public static Design current() {
		int i = OtterConfig.get().design;
		if (i < 0 || i >= ALL.length) i = 0;
		return ALL[i];
	}

	private static float frac(float v) {
		return v - (float) Math.floor(v);
	}

	private static int withAlpha(int color, float a) {
		int base = (color >>> 24) & 0xFF;
		int na = Math.max(0, Math.min(255, (int) (base * a)));
		return (na << 24) | (color & 0xFFFFFF);
	}

	public static void paintBackground(GuiGraphics g, int w, int h) {
		Design d = current();
		g.fillGradient(0, 0, w, h, d.top, d.bottom);
		if (d.mode == 0) return;

		float t = (System.currentTimeMillis() % 1_000_000L) / 1000f;
		for (int i = 0; i < 70; i++) {
			float rx = frac(i * 0.61803f + 0.13f);
			float ry = frac(i * 0.41421f + 0.37f);
			float sp = 0.03f + (i % 7) * 0.012f;
			float x;
			float y;
			float a = 1f;
			int s = (i % 3 == 0) ? 2 : 1;
			switch (d.mode) {
				case 1 -> {
					x = rx * w + (float) Math.sin(t * 0.8f + i) * 14f;
					y = frac(ry + t * sp) * h;
					s += 1;
				}
				case 2 -> {
					x = rx * w + (float) Math.sin(t * 1.3f + i) * 6f;
					y = (1f - frac(ry + t * sp)) * h;
					a = 0.4f + 0.6f * (y / h);
				}
				case 3, 5 -> {
					x = rx * w;
					y = ry * h;
					a = 0.25f + 0.75f * (float) Math.abs(Math.sin(t * 1.2f + i));
				}
				default -> {
					x = rx * w + (float) Math.sin(t * 0.5f + i) * 30f;
					y = ry * h + (float) Math.cos(t * 0.4f + i * 1.3f) * 20f;
					a = 0.3f + 0.7f * (float) Math.abs(Math.sin(t * 0.9f + i * 0.7f));
				}
			}
			g.fill((int) x, (int) y, (int) x + s, (int) y + s, withAlpha(d.particle, a));
		}

		if (d.mode == 5) {
			float f = (float) (Math.sin(t * 0.9f) * Math.sin(t * 2.7f));
			if (f > 0.92f) {
				g.fill(0, 0, w, h, withAlpha(0xFFFFFFFF, (f - 0.92f) * 5f));
			}
		}
	}

	public static void paintPanel(GuiGraphics g, int x, int y, int w, int h) {
		Design d = current();
		g.fill(x, y, x + w, y + h, d.panel);
		g.fill(x, y, x + w, y + 1, d.accent);
		g.fill(x, y + h - 1, x + w, y + h, d.accent);
		g.fill(x, y, x + 1, y + h, d.accent);
		g.fill(x + w - 1, y, x + w, y + h, d.accent);
	}
}
