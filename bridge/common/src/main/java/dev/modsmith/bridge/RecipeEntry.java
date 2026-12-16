package dev.modsmith.bridge;

import java.util.List;
import net.minecraft.world.item.ItemStack;

record RecipeEntry(String id, String type, ItemStack result, List<List<ItemStack>> ingredients) {
}
