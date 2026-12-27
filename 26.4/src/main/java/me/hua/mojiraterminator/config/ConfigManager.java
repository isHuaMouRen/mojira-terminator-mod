package me.hua.mojiraterminator.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.hua.mojiraterminator.MojiraTerminator;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ConfigManager {
	public static final String FILE_NAME = "mojira-terminator.json";

	private static final Logger LOGGER = MojiraTerminator.LOGGER;
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Map<String, Boolean> DEFAULTS = new LinkedHashMap<>();
	private static final Map<String, Boolean> FIXES = new LinkedHashMap<>();
	private static final java.util.Set<String> BOTH_SIDE_FIXES = java.util.Set.of(
		"mc14",
		"mc957",
		"mc1691",
		"mc6311",
		"mc6979"
	);

	static {
		DEFAULTS.put("mc14", true);
		DEFAULTS.put("mc577", true);
		DEFAULTS.put("mc957", true);
		DEFAULTS.put("mc1691", true);
		DEFAULTS.put("mc4490", true);
		DEFAULTS.put("mc6311", true);
		DEFAULTS.put("mc6637", true);
		DEFAULTS.put("mc6979", true);
	}

	private ConfigManager() {
	}

	public static synchronized void load() {
		FIXES.clear();
		FIXES.putAll(DEFAULTS);

		Path configFile = FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);

		if (Files.notExists(configFile)) {
			write(configFile);
			LOGGER.info("Created default config at {}", configFile);
			return;
		}

		try (Reader reader = Files.newBufferedReader(configFile)) {
			JsonElement root = JsonParser.parseReader(reader);
			if (!root.isJsonObject()) {
				LOGGER.warn("Invalid config {}; expected a JSON object", configFile);
				write(configFile);
				return;
			}

			JsonObject object = root.getAsJsonObject();
			for (String key : DEFAULTS.keySet()) {
				JsonElement value = object.get(key);
				if (value != null) {
					if (value.isJsonPrimitive() && value.getAsJsonPrimitive().isBoolean()) {
						FIXES.put(key, value.getAsBoolean());
					} else {
						LOGGER.warn("Invalid value for '{}' in {}; expected true or false", key, configFile);
					}
				}
			}
		} catch (IOException | RuntimeException exception) {
			LOGGER.error("Could not read config {}; using defaults", configFile, exception);
		}
	}

	public static boolean isEnabled(String fixId) {
		if (FIXES.isEmpty()) {
			load();
		}
		return FIXES.getOrDefault(fixId, false);
	}

	public static void logFixStates() {
		LOGGER.info("Fix status:");
		for (Map.Entry<String, Boolean> fix : FIXES.entrySet()) {
			LOGGER.info("{}: {}", fix.getKey(), fix.getValue() ? "enabled" : "disabled");
		}
	}

	public static java.util.Set<String> getBothSideFixes() {
		return BOTH_SIDE_FIXES;
	}

	public static java.util.List<String> getEnabledFixes(java.util.Set<String> scope) {
		java.util.List<String> enabled = new java.util.ArrayList<>();
		for (String fixId : scope) {
			if (isEnabled(fixId)) {
				enabled.add(fixId);
			}
		}
		return enabled;
	}

	private static void write(Path configFile) {
		try {
			Files.createDirectories(configFile.getParent());
			try (Writer writer = Files.newBufferedWriter(configFile)) {
				GSON.toJson(toJsonObject(), writer);
				writer.write('\n');
			}
		} catch (IOException exception) {
			LOGGER.error("Could not create config at {}", configFile, exception);
		}
	}

	private static JsonObject toJsonObject() {
		JsonObject object = new JsonObject();
		for (Map.Entry<String, Boolean> fix : FIXES.entrySet()) {
			object.addProperty(fix.getKey(), fix.getValue());
		}
		return object;
	}
}
