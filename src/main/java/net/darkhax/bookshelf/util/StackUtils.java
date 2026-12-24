package net.darkhax.bookshelf.util;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.core.Registry;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class StackUtils {
    
    /**
     * Checks if an item is a type of tool.
     *
     * @param type The tag for the type of tool. The tags used by most Fabric mods can be found
     *        in FabricToolTags.
     * @param stack The item to check.
     * @return Whether or not the item is the type of tool.
     */
    public static boolean hasToolType (Tag<Item> type, ItemStack stack) {
        
        return type.contains(stack.getItem());
    }
    
    /**
     * Reads an item from JSON. This supports the item, count, and nbt properties. The NBT can be
     * a string or a JSON object. The vanilla code for reading recipes does not support NBT.
     *
     * @param json The JSON to read.
     * @return The item that was read.
     */
    public static ItemStack fromJson (JsonObject json) {
        
        final ResourceLocation id = new ResourceLocation(GsonHelper.getAsString(json, "item"));
        final Item item = Registry.ITEM.getOptional(id).orElseThrow( () -> new JsonSyntaxException("Unknown item '" + id + "'"));
        final ItemStack stack = new ItemStack(item, GsonHelper.getAsInt(json, "count", 1));
        
        if (json.has("nbt")) {
            
            final JsonElement nbt = json.get("nbt");
            
            try {
                
                stack.setTag(TagParser.parseTag(nbt.isJsonObject() ? nbt.toString() : GsonHelper.convertToString(nbt, "nbt")));
            }
            
            catch (final CommandSyntaxException e) {
                
                throw new JsonSyntaxException("Invalid NBT for item '" + id + "'", e);
            }
        }
        
        return stack;
    }
}
