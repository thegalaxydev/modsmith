package dev.modsmith.bridge;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

final class Compat {
	private Compat() {
	}

	static ResourceLocation id(String id) {
		return ResourceLocation.parse(id);
	}

	static String key(ResourceKey<?> key) {
		return key.location().toString();
	}

	static ResourceKey<Level> dimension(String id) {
		return ResourceKey.create(Registries.DIMENSION, id(id));
	}

	static Optional<Item> item(String id) {
		return BuiltInRegistries.ITEM.getOptional(id(id));
	}

	@SuppressWarnings("unchecked")
	static Registry<Object> builtinRegistry(String id) {
		return (Registry<Object>) BuiltInRegistries.REGISTRY.get(id(id));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static Optional<Registry<Object>> dynamicRegistry(MinecraftServer server, String id) {
		return (Optional<Registry<Object>>) (Optional) server.registryAccess().registry((ResourceKey) ResourceKey.createRegistryKey(id(id)));
	}

	static List<String> registryIds(Registry<?> reg) {
		List<String> out = new ArrayList<>();
		for (ResourceLocation k : reg.keySet()) {
			out.add(k.toString());
		}
		return out;
	}

	static Object registryValue(Registry<Object> reg, String id) {
		return reg.get(id(id));
	}

	static String itemName(Item item) {
		return item.getDescription().getString();
	}

	static ServerLevel level(ServerPlayer player) {
		return player.serverLevel();
	}

	static void drop(ServerPlayer player, ItemStack stack) {
		player.drop(stack, false);
	}

	static CommandSourceStack asOperator(CommandSourceStack stack) {
		return stack.withPermission(4);
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static Map<String, String> properties(BlockState state) {
		Map<String, String> out = new LinkedHashMap<>();
		for (Map.Entry<Property<?>, Comparable<?>> e : state.getValues().entrySet()) {
			Property prop = e.getKey();
			out.put(prop.getName(), prop.getName((Comparable) e.getValue()));
		}
		return out;
	}

	static List<String> blockTags(BlockState state) {
		return state.getTags().map(t -> t.location().toString()).sorted().toList();
	}

	static String entityNbt(Entity entity) {
		return entity.saveWithoutId(new CompoundTag()).toString();
	}

	static List<RecipeEntry> recipes(MinecraftServer server) {
		List<RecipeEntry> out = new ArrayList<>();
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			Recipe<?> recipe = holder.value();
			List<List<ItemStack>> ingredients = new ArrayList<>();
			for (Ingredient ing : recipe.getIngredients()) {
				ingredients.add(Arrays.asList(ing.getItems()));
			}
			out.add(new RecipeEntry(holder.id().toString(), String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType())), recipe.getResultItem(server.registryAccess()), ingredients));
		}
		return out;
	}

	static List<TagEntry> tags(Registry<Object> reg, int maxMembers) {
		List<TagEntry> out = new ArrayList<>();
		reg.getTags().forEach(pair -> {
			List<String> members = new ArrayList<>();
			for (Holder<Object> holder : pair.getSecond()) {
				if (members.size() >= maxMembers) {
					break;
				}
				holder.unwrapKey().ifPresent(k -> members.add(k.location().toString()));
			}
			out.add(new TagEntry(pair.getFirst().location().toString(), pair.getSecond().size(), members));
		});
		return out;
	}

	static String gameVersion() {
		return SharedConstants.getCurrentVersion().getName();
	}

	static CompoundTag saveBlockEntity(BlockEntity be, Level level) {
		return be.saveWithFullMetadata(level.registryAccess());
	}

	static int maxStackSize(Item item) {
		return item.getDefaultMaxStackSize();
	}

	static float averageTickTime(MinecraftServer server) {
		return server.getCurrentSmoothedTickTime();
	}

	static CommandSourceStack withCallback(CommandSourceStack stack, BiConsumer<Boolean, Integer> callback) {
		return stack.withCallback((ok, r) -> callback.accept(ok, r));
	}
}
