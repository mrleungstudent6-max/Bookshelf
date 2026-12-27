package net.darkhax.bookshelf.internal.command;

import java.util.Map.Entry;
import java.util.StringJoiner;
import java.util.function.Function;

import com.google.gson.JsonObject;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.darkhax.bookshelf.crafting.item.IngredientNBT;
import net.darkhax.bookshelf.crafting.item.IngredientSerializers;
import net.darkhax.bookshelf.serialization.Serializers;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public class CommandHand {
    
    public CommandHand(LiteralArgumentBuilder<CommandSourceStack> root) {
        
        root.then(Commands.literal("hand").then(Commands.argument("type", new ArgumentTypeHandOutput()).executes(this::hand)));
    }
    
    private int hand (CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        
        final OutputType type = context.getArgument("type", OutputType.class);
        
        final ServerPlayer player = context.getSource().getPlayerOrException();
        final String outputText = type.converter.apply(player.getMainHandItem());
        
        final Component text = new TextComponent(outputText).withStyle(style -> {
            
            style.setColor(ChatFormatting.GREEN);
            style.setClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, outputText));
            style.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new TranslatableComponent("chat.copy.click")));
            style.setInsertion(outputText);
        });
        
        final Component component = ComponentUtils.wrapInSquareBrackets(text);
        
        context.getSource().sendSuccess(component, false);
        
        if (type == OutputType.RECIPE && player.getMainHandItem().hasTag()) {
            
            context.getSource().sendSuccess(CommandText.color(CommandText.translate("commands.bookshelf.hand.recipe.nbt"), ChatFormatting.YELLOW), false);
        }
        
        return 0;
    }
    
    public enum OutputType {
        
        STRING(OutputType::getAsString),
        INGREDIENT(OutputType::getAsIngredient),
        STACKJSON(OutputType::getAsStackJson),
        ID(OutputType::getAsID),
        HOLDER(OutputType::getAsHolder),
        TAGS(OutputType::getTags),
        FLUIDS(OutputType::getFluids),
        GIVE(HandFormats::give),
        RECIPE(HandFormats::recipe),
        LOOT_TABLE(HandFormats::lootTable);
        
        private final Function<ItemStack, String> converter;
        
        OutputType(Function<ItemStack, String> converter) {
            
            this.converter = converter;
        }
        
        private static String getAsString (ItemStack stack) {
            
            return stack.toString();
        }
        
        private static String getAsIngredient (ItemStack stack) {
            
            final JsonObject json = new JsonObject();
            json.addProperty("type", stack.hasTag() ? IngredientSerializers.getId(IngredientNBT.SERIALIZER).toString() : "minecraft:item");
            json.addProperty("item", Registry.ITEM.getKey(stack.getItem()).toString());
            json.addProperty("count", stack.getCount());
            
            if (stack.hasTag()) {
                
                json.addProperty("nbt", stack.getTag().toString());
            }
            
            return json.toString();
        }
        
        private static String getAsStackJson (ItemStack stack) {
            
            return Serializers.ITEMSTACK.write(stack).toString();
        }
        
        public static String getAsID (ItemStack stack) {
            
            return Registry.ITEM.getKey(stack.getItem()).toString();
        }
        
        public static String getAsHolder (ItemStack stack) {
            
            final ResourceLocation itemId = Registry.ITEM.getKey(stack.getItem());
            return "public static final Item " + itemId.getPath().toUpperCase() + " = Registry.ITEM.get(new ResourceLocation(\"" + itemId.toString() + "\"));";
        }
        
        public static String getTags (ItemStack stack) {
            
            final StringJoiner joiner = new StringJoiner("\n");
            
            for (final Entry<ResourceLocation, Tag<Item>> tag : ItemTags.getAllTags().getAllTags().entrySet()) {
                
                if (tag.getValue().contains(stack.getItem())) {
                    
                    joiner.add(tag.getKey().toString());
                }
            }
            
            return joiner.toString();
        }
        
        public static String getFluids (ItemStack stack) {
            
            final StringJoiner joiner = new StringJoiner("\n");
            
            // There is no common API for items that hold fluids in this version of Fabric.
            if (stack.getItem() instanceof BucketItem) {
                
                final Fluid fluid = ((BucketItem) stack.getItem()).content;
                
                if (fluid != Fluids.EMPTY) {
                    
                    joiner.add(Registry.FLUID.getKey(fluid).toString());
                }
            }
            
            return joiner.toString();
        }
    }
}
