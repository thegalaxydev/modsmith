package dev.modsmith.bridge;

import java.util.ArrayList;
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
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.util.Prediction;
import net.minecraft.util.ProblemReporter;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.TagValueOutput;

final class Compat {
	private Compat() {
	}

	static Identifier id(String id) {
		return Identifier.parse(id);
	}

	static String key(ResourceKey<?> key) {
		return key.identifier().toString();
	}

	static ResourceKey<Level> dimension(String id) {
		return ResourceKey.create(Registries.DIMENSION, id(id));
	}

	static Optional<Item> item(String id) {
		return BuiltInRegistries.ITEM.getOptional(id(id));
	}

	@SuppressWarnings("unchecked")
	static Registry<Object> builtinRegistry(String id) {
		return (Registry<Object>) BuiltInRegistries.REGISTRY.getValue(id(id));
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	static Optional<Registry<Object>> dynamicRegistry(MinecraftServer server, String id) {
		return (Optional<Registry<Object>>) (Optional) server.registryAccess().lookup((ResourceKey) ResourceKey.createRegistryKey(id(id)));
	}

	static List<String> registryIds(Registry<?> reg) {
		List<String> out = new ArrayList<>();
		for (Identifier k : reg.keySet()) {
			out.add(k.toString());
		}
		return out;
	}

	static Object registryValue(Registry<Object> reg, String id) {
		return reg.getValue(id(id));
	}

	static String itemName(Item item) {
		return item.getName(new ItemStack(item)).getString();
	}

	static ServerLevel level(ServerPlayer player) {
		return player.level();
	}

	static void drop(ServerPlayer player, ItemStack stack) {
		player.drop(stack, false, Prediction.SERVER_ONLY);
	}

	static CommandSourceStack asOperator(CommandSourceStack stack) {
		return stack.withPermission(LevelBasedPermissionSet.OWNER);
	}

	static Map<String, String> properties(BlockState state) {
		Map<String, String> out = new LinkedHashMap<>();
		state.getValues().forEach(v -> out.put(v.property().getName(), v.valueName()));
		return out;
	}

	static List<String> blockTags(BlockState state) {
		return state.typeHolder().tags().map(t -> t.location().toString()).sorted().toList();
	}

	static String entityNbt(Entity entity) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, entity.registryAccess());
		entity.saveWithoutId(output);
		return output.buildResult().toString();
	}

	static List<RecipeEntry> recipes(MinecraftServer server) {
		ContextMap context = SlotDisplayContext.fromLevel(server.overworld());
		List<RecipeEntry> out = new ArrayList<>();
		for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
			Recipe<?> recipe = holder.value();
			ItemStack result = ItemStack.EMPTY;
			for (RecipeDisplay display : recipe.display()) {
				result = display.result().resolveForFirstStack(context);
				if (!result.isEmpty()) {
					break;
				}
			}
			List<List<ItemStack>> ingredients = new ArrayList<>();
			for (Ingredient ing : recipe.placementInfo().ingredients()) {
				ingredients.add(ing.items().limit(8).map(h -> new ItemStack(h.value())).toList());
			}
			out.add(new RecipeEntry(key(holder.id()), String.valueOf(BuiltInRegistries.RECIPE_TYPE.getKey(recipe.getType())), result, ingredients));
		}
		return out;
	}

	static List<TagEntry> tags(Registry<Object> reg, int maxMembers) {
		List<TagEntry> out = new ArrayList<>();
		reg.getTags().forEach(named -> {
			List<String> members = new ArrayList<>();
			for (Holder<Object> holder : named) {
				if (members.size() >= maxMembers) {
					break;
				}
				holder.unwrapKey().ifPresent(k -> members.add(key(k)));
			}
			out.add(new TagEntry(named.key().location().toString(), named.size(), members));
		});
		return out;
	}

	static String gameVersion() {
		return SharedConstants.getCurrentVersion().name();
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
