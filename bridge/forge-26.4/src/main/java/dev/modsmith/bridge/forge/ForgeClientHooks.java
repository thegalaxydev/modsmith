package dev.modsmith.bridge.forge;

import dev.modsmith.bridge.ClientTickQueue;
import net.minecraftforge.event.TickEvent;

public final class ForgeClientHooks {
	private ForgeClientHooks() {
	}

	public static void register() {
		TickEvent.ClientTickEvent.Pre.BUS.addListener(ForgeClientHooks::onClientTick);
	}

	private static void onClientTick(TickEvent.ClientTickEvent.Pre event) {
		ClientTickQueue.drain();
	}
}
