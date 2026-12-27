package net.darkhax.bookshelf.internal.command;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Turns items into things that can be used in commands and data packs.
 */
public final class HandFormats {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    /**
     * Gets a command that gives the item with the same NBT data and count.
     */
    public static String give(ItemStack stack) {
        return "/give @s " + id(stack) + (stack.hasTag() ? stack.getTag().toString() : "") + (stack.getCount() > 1 ? " " + stack.getCount() : "");
    }

    /**
     * Gets a recipe file that crafts the item. The ingredient is only an example and is meant to be replaced.
     */
    public static String recipe(ItemStack stack) {
        final JsonObject ingredient = new JsonObject();
        ingredient.addProperty("item", "minecraft:stick");
        final JsonObject result = new JsonObject();
        result.addProperty("item", id(stack));
        result.addProperty("count", stack.getCount());
        if (stack.hasTag()) {
            result.addProperty("nbt", stack.getTag().toString());
        }
        final JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shapeless");
        recipe.add("ingredients", array(ingredient));
        recipe.add("result", result);
        return GSON.toJson(recipe);
    }

    /**
     * Gets a loot table file that always generates the item with the same NBT data and count.
     */
    public static String lootTable(ItemStack stack) {
        final JsonArray functions = new JsonArray();
        if (stack.getCount() > 1) {
            final JsonObject count = new JsonObject();
            count.addProperty("function", "minecraft:set_count");
            count.addProperty("count", stack.getCount());
            functions.add(count);
        }
        if (stack.hasTag()) {
            final JsonObject nbt = new JsonObject();
            nbt.addProperty("function", "minecraft:set_nbt");
            nbt.addProperty("tag", stack.getTag().toString());
            functions.add(nbt);
        }
        final JsonObject entry = new JsonObject();
        entry.addProperty("type", "minecraft:item");
        entry.addProperty("name", id(stack));
        if (functions.size() > 0) {
            entry.add("functions", functions);
        }
        final JsonObject pool = new JsonObject();
        pool.addProperty("rolls", 1);
        pool.add("entries", array(entry));
        final JsonObject table = new JsonObject();
        table.addProperty("type", "minecraft:generic");
        table.add("pools", array(pool));
        return GSON.toJson(table);
    }

    private static JsonArray array(JsonObject element) {
        final JsonArray array = new JsonArray();
        array.add(element);
        return array;
    }

    private static String id(ItemStack stack) {
        return ForgeRegistries.ITEMS.getKey(stack.getItem()).toString();
    }
}
