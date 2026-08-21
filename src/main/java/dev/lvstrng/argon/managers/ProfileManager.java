package dev.lvstrng.argon.managers;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.lvstrng.argon.TitansClient;
import dev.lvstrng.argon.module.Module;
import dev.lvstrng.argon.module.setting.BooleanSetting;
import dev.lvstrng.argon.module.setting.KeybindSetting;
import dev.lvstrng.argon.module.setting.MinMaxSetting;
import dev.lvstrng.argon.module.setting.ModeSetting;
import dev.lvstrng.argon.module.setting.NumberSetting;
import dev.lvstrng.argon.module.setting.Setting;
import dev.lvstrng.argon.module.setting.StringSetting;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public final class ProfileManager {
	private static final String PROFILE_FOLDER_NAME = "TitansClient";
	private String currentProfile = "default";

	private final Gson gson = new Gson();
	private Path profileFolderPath;
	private Path profilePath;
	private JsonObject profile;

	public ProfileManager() {
		updateProfilePath(currentProfile);
	}

	public String getCurrentProfile() {
		return currentProfile;
	}

	public List<String> listProfiles() {
		List<String> profiles = new ArrayList<>();
		try {
			updateProfilePath(currentProfile);
			if (Files.exists(profileFolderPath)) {
				File folder = profileFolderPath.toFile();
				File[] files = folder.listFiles((dir, name) -> name.endsWith(".json"));
				if (files != null) {
					for (File file : files) {
						profiles.add(file.getName().replace(".json", ""));
					}
				}
			}
		} catch (Exception ignored) {
		}
		if (profiles.isEmpty()) profiles.add("default");
		return profiles;
	}

	public boolean loadProfile(String name) {
		try {
			updateProfilePath(name);
			if (!Files.isRegularFile(profilePath)) {
				// Revert path if not found
				updateProfilePath(currentProfile);
				return false;
			}

			profile = gson.fromJson(Files.readString(profilePath), JsonObject.class);
			if (profile == null) {
				updateProfilePath(currentProfile);
				return false;
			}

			for (Module module : TitansClient.INSTANCE.getModuleManager().getModules()) {
				JsonElement moduleJson = profile.get(String.valueOf(TitansClient.INSTANCE.getModuleManager().getModules().indexOf(module)));
				if (moduleJson == null || !moduleJson.isJsonObject()) {
					continue;
				}

				JsonObject moduleConfig = moduleJson.getAsJsonObject();
				loadModule(module, moduleConfig);
			}
			currentProfile = name;
			return true;
		} catch (Exception e) {
			updateProfilePath(currentProfile);
			return false;
		}
	}

	public void loadProfile() {
		loadProfile(currentProfile);
	}

	public void saveProfile(String name) {
		try {
			updateProfilePath(name);
			Files.createDirectories(profileFolderPath);
			profile = new JsonObject();

			for (Module module : TitansClient.INSTANCE.getModuleManager().getModules()) {
				JsonObject moduleConfig = new JsonObject();
				moduleConfig.addProperty("enabled", module.isEnabled());

				for (Setting<?> setting : module.getSettings()) {
					saveSetting(moduleConfig, module, setting);
				}

				profile.add(String.valueOf(TitansClient.INSTANCE.getModuleManager().getModules().indexOf(module)), moduleConfig);
			}

			Files.writeString(profilePath, gson.toJson(profile));
			currentProfile = name;
		} catch (Exception ignored) {
		}
	}

	public void saveProfile() {
		saveProfile(currentProfile);
	}

	private void updateProfilePath(String name) {
		Path basePath = System.getProperty("os.name").toLowerCase().contains("win")
				? Paths.get(System.getProperty("java.io.tmpdir"))
				: Paths.get(System.getProperty("user.home"));

		profileFolderPath = basePath.resolve(PROFILE_FOLDER_NAME);
		profilePath = profileFolderPath.resolve(name + ".json");
	}

	private void loadModule(Module module, JsonObject moduleConfig) {
		JsonElement enabledJson = moduleConfig.get("enabled");
		if (enabledJson != null && enabledJson.isJsonPrimitive() && enabledJson.getAsBoolean()) {
			module.setEnabled(true);
		} else {
			module.setEnabled(false);
		}

		for (Setting<?> setting : module.getSettings()) {
			JsonElement settingJson = moduleConfig.get(String.valueOf(module.getSettings().indexOf(setting)));
			if (settingJson == null) {
				continue;
			}

			loadSetting(module, setting, settingJson);
		}
	}

	private void loadSetting(Module module, Setting<?> setting, JsonElement settingJson) {
		if (setting instanceof BooleanSetting booleanSetting) {
			booleanSetting.setValue(settingJson.getAsBoolean());
		} else if (setting instanceof ModeSetting<?> modeSetting) {
			modeSetting.setModeIndex(settingJson.getAsInt());
		} else if (setting instanceof NumberSetting numberSetting) {
			numberSetting.setValue(settingJson.getAsDouble());
		} else if (setting instanceof KeybindSetting keybindSetting) {
			int key = settingJson.getAsInt();
			keybindSetting.setKey(key);
			if (keybindSetting.isModuleKey()) {
				module.setKey(key);
			}
		} else if (setting instanceof StringSetting stringSetting) {
			stringSetting.setValue(settingJson.getAsString());
		} else if (setting instanceof MinMaxSetting minMaxSetting && settingJson.isJsonObject()) {
			JsonObject minMaxObject = settingJson.getAsJsonObject();
			if (minMaxObject.has("1")) minMaxSetting.setMinValue(minMaxObject.get("1").getAsDouble());
			if (minMaxObject.has("2")) minMaxSetting.setMaxValue(minMaxObject.get("2").getAsDouble());
		}
	}

	private void saveSetting(JsonObject moduleConfig, Module module, Setting<?> setting) {
		String settingIndex = String.valueOf(module.getSettings().indexOf(setting));

		if (setting instanceof BooleanSetting booleanSetting) {
			moduleConfig.addProperty(settingIndex, booleanSetting.getValue());
		} else if (setting instanceof ModeSetting<?> modeSetting) {
			moduleConfig.addProperty(settingIndex, modeSetting.getModeIndex());
		} else if (setting instanceof NumberSetting numberSetting) {
			moduleConfig.addProperty(settingIndex, numberSetting.getValue());
		} else if (setting instanceof KeybindSetting keybindSetting) {
			moduleConfig.addProperty(settingIndex, keybindSetting.getKey());
		} else if (setting instanceof StringSetting stringSetting) {
			moduleConfig.addProperty(settingIndex, stringSetting.getValue());
		} else if (setting instanceof MinMaxSetting minMaxSetting) {
			JsonObject minMaxObject = new JsonObject();
			minMaxObject.addProperty("1", minMaxSetting.getMinValue());
			minMaxObject.addProperty("2", minMaxSetting.getMaxValue());
			moduleConfig.add(settingIndex, minMaxObject);
		}
	}
}
