package dev.modsmith.bridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

final class ClientCompat {
	private ClientCompat() {
	}

	static void createFreshLevel(Minecraft mc, String name, LevelSettings settings, WorldOptions options, boolean flat) {
		mc.createWorldOpenFlows().createFreshLevel(name, settings, options, registries -> registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(flat ? WorldPresets.FLAT : WorldPresets.NORMAL).value().createWorldDimensions(), new TitleScreen());
	}

	static void openWorld(Minecraft mc, String name) {
		mc.createWorldOpenFlows().openWorld(name, () -> mc.setScreen(new TitleScreen()));
	}
}
