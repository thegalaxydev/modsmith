package dev.modsmith.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class ClientCompat {
	private ClientCompat() {
	}

	static CompletableFuture<JsonElement> screenshot(Minecraft mc) {
		CompletableFuture<JsonElement> result = new CompletableFuture<>();
		mc.execute(() -> {
			try {
				Screenshot.takeScreenshot(mc.gameRenderer.mainRenderTarget(), image -> {
					try {
						Path file = Files.createTempFile("modsmith-screenshot", ".png");
						try {
							image.writeToFile(file);
							JsonObject o = new JsonObject();
							o.addProperty("width", image.getWidth());
							o.addProperty("height", image.getHeight());
							o.addProperty("png", Base64.getEncoder().encodeToString(Files.readAllBytes(file)));
							result.complete(o);
						} finally {
							Files.deleteIfExists(file);
						}
					} catch (java.io.IOException | RuntimeException e) {
						result.completeExceptionally(new IllegalStateException("Could not encode screenshot: " + e.getMessage()));
					} finally {
						image.close();
					}
				});
			} catch (RuntimeException e) {
				result.completeExceptionally(e);
			}
		});
		return result;
	}

	static Object screen(Minecraft mc) {
		return mc.gui.screen();
	}

	static void closeScreen(Minecraft mc) {
		mc.gui.setScreen(null);
	}

	static boolean loading(Minecraft mc) {
		return mc.gui.overlay() != null;
	}

	static void createWorld(Minecraft mc, String name, long seed, boolean flat) {
		LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, new LevelSettings.DifficultySettings(Difficulty.PEACEFUL, false, false), true, WorldDataConfiguration.DEFAULT);
		mc.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(seed, false, false), registries -> registries.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(flat ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
	}

	static void openWorld(Minecraft mc, String name) {
		mc.createWorldOpenFlows().openWorld(name, () -> mc.gui.setScreen(new TitleScreen()));
	}
}
