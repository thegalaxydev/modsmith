package dev.modsmith.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.NativeImage;
import java.util.Base64;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class ClientCompat {
	private ClientCompat() {
	}

	static CompletableFuture<JsonElement> screenshot(Minecraft mc) {
		return CompletableFuture.supplyAsync(() -> {
			NativeImage image = Screenshot.takeScreenshot(mc.getMainRenderTarget());
			try {
				JsonObject o = new JsonObject();
				o.addProperty("width", image.getWidth());
				o.addProperty("height", image.getHeight());
				o.addProperty("png", Base64.getEncoder().encodeToString(image.asByteArray()));
				return (JsonElement) o;
			} catch (java.io.IOException e) {
				throw new IllegalStateException("Could not encode screenshot: " + e.getMessage());
			} finally {
				image.close();
			}
		}, mc);
	}

	static Object screen(Minecraft mc) {
		return mc.screen;
	}

	static void closeScreen(Minecraft mc) {
		mc.setScreen(null);
	}

	static boolean loading(Minecraft mc) {
		return mc.getOverlay() != null;
	}

	static void createWorld(Minecraft mc, String name, long seed, boolean flat) {
		LevelSettings settings = new LevelSettings(name, GameType.CREATIVE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
		mc.createWorldOpenFlows().createFreshLevel(name, settings, new WorldOptions(seed, false, false), registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(flat ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
	}

	static void openWorld(Minecraft mc, String name) {
		mc.createWorldOpenFlows().openWorld(name, () -> mc.setScreen(new TitleScreen()));
	}
}
