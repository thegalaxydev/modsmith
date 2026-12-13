package dev.modsmith.bridge;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

final class Compat {
	private Compat() {
	}

	static ResourceLocation id(String id) {
		return ResourceLocation.parse(id);
	}

	static CompoundTag saveBlockEntity(BlockEntity be, Level level) {
		return be.saveWithFullMetadata(level.registryAccess());
	}

	static int maxStackSize(Item item) {
		return item.getDefaultMaxStackSize();
	}

	static List<RecipeEntry> recipes(MinecraftServer server) {
		List<RecipeEntry> out = new ArrayList<>();
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			out.add(new RecipeEntry(holder.id(), holder.value()));
		}
		return out;
	}

	static float averageTickTime(MinecraftServer server) {
		return server.getCurrentSmoothedTickTime();
	}

	static CommandSourceStack withCallback(CommandSourceStack stack, BiConsumer<Boolean, Integer> callback) {
		return stack.withCallback((ok, r) -> callback.accept(ok, r));
	}
}
