package dev.otter.essentials.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.ArrayList;

public class OtterConfig {
	public boolean enabled = true;
	public boolean dropProtection = true;
	public boolean counterHud = true;
	public int design = 0;
	public Set<String> protectedItems = new LinkedHashSet<>(List.of(
			"minecraft:totem_of_undying", "minecraft:elytra", "minecraft:mace"));
	public Set<String> countedItems = new LinkedHashSet<>(List.of(
			"minecraft:ender_pearl", "minecraft:totem_of_undying", "minecraft:end_crystal"));
	public Map<String, List<String>> snapshots = new LinkedHashMap<>();

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("otter_essentials.json");
	private static OtterConfig instance;

	public static OtterConfig get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	private static OtterConfig load() {
		try {
			if (Files.exists(FILE)) {
				try (Reader r = Files.newBufferedReader(FILE)) {
					OtterConfig c = GSON.fromJson(r, OtterConfig.class);
					if (c != null) {
						return c.fix();
					}
				}
			}
		} catch (Exception ignored) {
			// kaputte Datei -> Standardwerte
		}
		return new OtterConfig();
	}

	private OtterConfig fix() {
		if (protectedItems == null) protectedItems = new LinkedHashSet<>();
		if (countedItems == null) countedItems = new LinkedHashSet<>();
		if (snapshots == null) snapshots = new LinkedHashMap<>();
		return this;
	}

	public void save() {
		try (Writer w = Files.newBufferedWriter(FILE)) {
			GSON.toJson(this, w);
		} catch (Exception ignored) {
			// Speichern ist optional
		}
	}
}
