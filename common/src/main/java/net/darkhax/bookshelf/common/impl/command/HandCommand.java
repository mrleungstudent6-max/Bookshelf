package net.darkhax.bookshelf.common.impl.command;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JsonOps;
import net.darkhax.bookshelf.common.api.commands.IEnumCommand;
import net.darkhax.bookshelf.common.api.data.codecs.map.MapCodecs;
import net.darkhax.bookshelf.common.api.util.CommandHelper;
import net.darkhax.bookshelf.common.api.util.TextHelper;
import net.darkhax.bookshelf.common.impl.Constants;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.function.BiFunction;
import java.util.function.Function;

public enum HandCommand implements IEnumCommand {

    ID((stack, level) -> TextHelper.copyText(Objects.requireNonNull(level.registryAccess().registryOrThrow(Registries.ITEM).getKey(stack.getItem())).toString())),
    STRING((stack, level) -> TextHelper.copyText(stack.toString())),
    INGREDIENT(json(MapCodecs.INGREDIENT.get(), (stack, level) -> Ingredient.of(stack))),
    STACK_JSON(json(MapCodecs.ITEM_STACK.get(), (stack, level) -> stack)),
    STACK_NBT(nbt(MapCodecs.ITEM_STACK.get(), (stack, level) -> stack)),
    COMPONENTS((stack, level) -> {
        final StringJoiner joiner = new StringJoiner("\n");
        stack.getComponents().stream().sorted(Comparator.comparing(r -> r.type().toString())).forEach(component -> {
            joiner.add(component.type() + " = " + unsafeEncode(Objects.requireNonNull(component.type().codec()), NbtOps.INSTANCE, component.value(), level));
        });
        return TextHelper.copyText(joiner.toString());
    }),
    TAGS(((stack, level) -> {
        final StringJoiner joiner = new StringJoiner("\n");
        stack.getTags().map(key -> key.location().toString()).sorted().forEach(joiner::add);
        return TextHelper.copyText(joiner.toString());
    })),

    /**
     * A command that gives the item with the same components and count.
     */
    GIVE((stack, level) -> {
        final String item = serialize(stack, level);
        return TextHelper.copyText("/give @s " + item + (stack.getCount() > 1 ? " " + stack.getCount() : ""));
    }),

    /**
     * A recipe file that crafts the item. The ingredient is only an example and is meant to be replaced.
     */
    RECIPE((stack, level) -> {
        final JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", "minecraft:stick");
        final JsonArray ingredients = new JsonArray();
        ingredients.add(ingredient);
        final JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.addProperty("category", "misc");
        recipe.add("ingredients", ingredients);
        recipe.add("result", encodeJson(ItemStack.CODEC, stack, level));
        return TextHelper.copyText(Constants.GSON_PRETTY.toJson(recipe));
    }),

    /**
     * A loot table file that always generates the item with the same components and count.
     */
    LOOT_TABLE((stack, level) -> {
        final JsonArray functions = new JsonArray();
        if (stack.getCount() > 1) {
            final JsonObject setCount = new JsonObject();
            setCount.addProperty("function", "minecraft:set_count");
            setCount.addProperty("count", stack.getCount());
            functions.add(setCount);
        }
        if (!stack.getComponentsPatch().isEmpty()) {
            final JsonObject setComponents = new JsonObject();
            setComponents.addProperty("function", "minecraft:set_components");
            setComponents.add("components", encodeJson(DataComponentPatch.CODEC, stack.getComponentsPatch(), level));
            functions.add(setComponents);
        }
        final JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
        if (!functions.isEmpty()) {
            entry.add("functions", functions);
        }
        final JsonArray entries = new JsonArray();
        entries.add(entry);
        final JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("entries", entries);
        final JsonArray pools = new JsonArray();
        pools.add(pool);
        final JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:generic");
        table.add("pools", pools);
        return TextHelper.copyText(Constants.GSON_PRETTY.toJson(table));
    });

    private final ItemFormat format;

    HandCommand(ItemFormat format) {
        this.format = format;
    }

    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        final CommandSourceStack source = context.getSource();
        if (source.getEntity() instanceof LivingEntity living) {
            context.getSource().sendSuccess(() -> getFormattedResults(context.getSource().getLevel(), living.getMainHandItem()), false);
        }
        return Command.SINGLE_SUCCESS;
    }

    private Component getFormattedResults(ServerLevel level, ItemStack stack) {
        if (stack.isEmpty()) {
            return Component.translatable("commands.bookshelf.hand.error.not_air").withStyle(ChatFormatting.RED);
        }
        try {
            return TextHelper.withHover(this.format.formatItem(stack, level), CommandText.translate("commands.bookshelf.copy"));
        }
        catch (Throwable e) {
            Constants.LOG.error("Encountered an error when formatting item as {}.", this.name(), e);
        }
        return Component.translatable("commands.bookshelf.hand.error.internal").withStyle(ChatFormatting.RED);
    }

    private static <T> JsonElement encodeJson(Codec<T> codec, T value, ServerLevel level) {
        return codec.encodeStart(level.registryAccess().createSerializationContext(JsonOps.INSTANCE), value).getOrThrow();
    }

    /**
     * Gets the item and the changes to its components in the format that is used by commands. Commands in this version
     * can not remove a component that the item has by default, so removed components are not included.
     */
    private static String serialize(ItemStack stack, ServerLevel level) {
        final CompoundTag patch = (CompoundTag) DataComponentPatch.CODEC.encodeStart(level.registryAccess().createSerializationContext(NbtOps.INSTANCE), stack.getComponentsPatch()).getOrThrow();
        final StringJoiner components = new StringJoiner(",", "[", "]").setEmptyValue("");
        for (String key : patch.getAllKeys()) {
            if (!key.startsWith("!")) {
                components.add(key + "=" + patch.get(key));
            }
        }
        return BuiltInRegistries.ITEM.getKey(stack.getItem()) + components.toString();
    }

    private static <T> ItemFormat json(Codec<T> codec, BiFunction<ItemStack, ServerLevel, T> mapper) {
        return fromCodec(JsonOps.INSTANCE, Constants.GSON_PRETTY::toJson, codec, mapper);
    }

    private static <T> ItemFormat nbt(Codec<T> codec, BiFunction<ItemStack, ServerLevel, T> mapper) {
        return fromCodec(NbtOps.INSTANCE, Tag::toString, codec, mapper);
    }

    private static <T, D> ItemFormat fromCodec(DynamicOps<D> ops, Function<D, String> dataFormatter, Codec<T> codec, BiFunction<ItemStack, ServerLevel, T> mapper) {
        return (stack, level) -> {
            final T value = mapper.apply(stack, level);
            final D data = codec.encodeStart(level.registryAccess().createSerializationContext(ops), value).getOrThrow();
            return TextHelper.copyText(dataFormatter.apply(data));
        };
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static <T> T unsafeEncode(Codec codec, DynamicOps<T> ops, Object input, ServerLevel level) {
        return (T) codec.encodeStart(level.registryAccess().createSerializationContext(ops), input).getOrThrow();
    }

    @Override
    public String getCommandName() {
        return this.name().toLowerCase(Locale.ROOT);
    }

    public static LiteralArgumentBuilder<CommandSourceStack> build(CommandBuildContext context) {
        return CommandHelper.buildFromEnum("hand", HandCommand.class);
    }

    interface ItemFormat {
        Component formatItem(ItemStack stack, ServerLevel level);
    }
}