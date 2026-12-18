package dev.otter.essentials.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

public final class ItemUtil {
	private ItemUtil() {}

	public static String id(ItemStack stack) {
		return BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
	}

	public static String heldId() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return null;
		ItemStack s = mc.player.getMainHandItem();
		return s.isEmpty() ? null : id(s);
	}

	public static String pretty(String id) {
		String path = id.substring(id.indexOf(':') + 1);
		StringBuilder sb = new StringBuilder();
		for (String part : path.split("_")) {
			if (part.isEmpty()) continue;
			if (sb.length() > 0) sb.append(' ');
			sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
		}
		return sb.toString();
	}

	public static int count(Inventory inv, String id) {
		int n = 0;
		for (int i = 0; i < inv.getContainerSize(); i++) {
			ItemStack s = inv.getItem(i);
			if (!s.isEmpty() && id(s).equals(id)) {
				n += s.getCount();
			}
		}
		return n;
	}
}
