package dev.otter.essentials.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

public class OtterEssentialsClient implements ClientModInitializer {
	private static KeyMapping openKey;
	private static boolean pendingOpen = false;

	@Override
	public void onInitializeClient() {
		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath("otter_essentials", "main"));
		openKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
				"key.otter_essentials.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

		// /otter öffnet das Menü auch per Chat-Befehl
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(ClientCommandManager.literal("otter").executes(ctx -> {
					pendingOpen = true;
					return 1;
				})));

		ClientTickEvents.START_CLIENT_TICK.register(OtterEssentialsClient::onTick);
		HudRenderCallback.EVENT.register((graphics, tickCounter) -> renderCounter(graphics));
	}

	private static void onTick(Minecraft mc) {
		while (openKey.consumeClick()) {
			pendingOpen = true;
		}
		if (pendingOpen && mc.screen == null && mc.player != null) {
			pendingOpen = false;
			mc.setScreen(new MainScreen(null));
		}

		// Drop Protection: Q-Drücke verschlucken, solange ein geschütztes Item in der Hand ist
		OtterConfig c = OtterConfig.get();
		if (mc.player != null && mc.screen == null && c.enabled && c.dropProtection) {
			ItemStack held = mc.player.getMainHandItem();
			if (!held.isEmpty() && c.protectedItems.contains(ItemUtil.id(held))) {
				boolean blocked = false;
				while (mc.options.keyDrop.consumeClick()) {
					blocked = true;
				}
				if (blocked) {
					mc.player.displayClientMessage(
							Component.literal("Drop Protection: " + held.getHoverName().getString() + " gesichert"), true);
				}
			}
		}
	}

	private static void renderCounter(net.minecraft.client.gui.GuiGraphics g) {
		OtterConfig c = OtterConfig.get();
		Minecraft mc = Minecraft.getInstance();
		if (!c.enabled || !c.counterHud || mc.player == null || mc.options.hideGui || c.countedItems.isEmpty()) {
			return;
		}
		List<String> lines = new ArrayList<>();
		int maxW = 0;
		for (String id : c.countedItems) {
			String text = ItemUtil.pretty(id) + " x" + ItemUtil.count(mc.player.getInventory(), id);
			lines.add(text);
			maxW = Math.max(maxW, mc.font.width(text));
		}
		int x = 6;
		int y = 6;
		Design d = Design.current();
		g.fill(x - 3, y - 3, x + maxW + 3, y + lines.size() * 10 + 1, 0x99000000);
		g.fill(x - 3, y - 3, x - 2, y + lines.size() * 10 + 1, d.accent());
		for (int i = 0; i < lines.size(); i++) {
			g.drawString(mc.font, lines.get(i), x, y + i * 10, 0xFFFFFFFF);
		}
	}
}
