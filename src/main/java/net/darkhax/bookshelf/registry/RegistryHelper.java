package net.darkhax.bookshelf.registry;

import org.apache.logging.log4j.Logger;

import net.darkhax.bookshelf.block.IBookshelfBlock;
import net.darkhax.bookshelf.loot.modifier.LootModifierSerializer;
import net.minecraft.core.Registry;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.Motive;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class RegistryHelper {
    
    public final String modid;
    
    public final CommandRegistry commands;
    public final TradeRegistry trades;
    public final RecipeTypeRegistry recipeTypes;
    public final IngredientRegistry ingredients;
    public final CustomRegistryHelper registries;
    public final BannerRegistry banners;
    public final LootConditionRegistry lootConditions;
    
    public final GameRegistryHelper<Block> blocks;
    public final GameRegistryHelper<Item> items;
    public final GameRegistryHelper<BlockEntityType<?>> tileEntities;
    public final GameRegistryHelper<RecipeSerializer<?>> recipeSerializers;
    public final GameRegistryHelper<MenuType<?>> containerTypes;
    public final GameRegistryHelper<EntityType<?>> entityTypes;
    public final GameRegistryHelper<Motive> paintings;
    public final GameRegistryHelper<MobEffect> effects;
    public final GameRegistryHelper<Potion> potions;
    public final GameRegistryHelper<Enchantment> enchantments;
    public final GameRegistryHelper<LootModifierSerializer<?>> lootModifiers;
    
    public RegistryHelper(String modid, Logger logger) {
        
        this.modid = modid;
        
        this.commands = new CommandRegistry(logger);
        this.trades = new TradeRegistry(logger);
        this.recipeTypes = new RecipeTypeRegistry(modid, logger);
        this.ingredients = new IngredientRegistry(modid, logger);
        this.registries = new CustomRegistryHelper(modid, logger);
        this.lootConditions = new LootConditionRegistry(modid, logger);
        
        this.blocks = new GameRegistryHelper<>(logger, modid, "Block", Registry.BLOCK);
        this.items = new GameRegistryHelper<>(logger, modid, "Item", Registry.ITEM);
        this.tileEntities = new GameRegistryHelper<>(logger, modid, "BlockEntityType", Registry.BLOCK_ENTITY_TYPE);
        this.recipeSerializers = new GameRegistryHelper<>(logger, modid, "RecipeSerializer", Registry.RECIPE_SERIALIZER);
        this.containerTypes = new GameRegistryHelper<>(logger, modid, "MenuType", Registry.MENU);
        this.entityTypes = new GameRegistryHelper<>(logger, modid, "EntityType", Registry.ENTITY_TYPE);
        this.paintings = new GameRegistryHelper<>(logger, modid, "Motive", Registry.MOTIVE);
        this.effects = new GameRegistryHelper<>(logger, modid, "MobEffect", Registry.MOB_EFFECT);
        this.potions = new GameRegistryHelper<>(logger, modid, "Potion", Registry.POTION);
        this.enchantments = new GameRegistryHelper<>(logger, modid, "Enchantment", Registry.ENCHANTMENT);
        this.lootModifiers = new GameRegistryHelper<>(logger, modid, "LootModifierSerializer", LootModifierSerializer.REGISTRY);
        this.banners = new BannerRegistry(modid, logger, this.items);
        
        this.blocks.addRegisterListener(this::generateBlockItem);
        // TODO Mobs
        // TODO Spawn Eggs
    }
    
    public RegistryHelper withItemGroup (CreativeModeTab group) {
        
        this.items.addRegisterListener( (registry, item) -> item.category = group);
        return this;
    }
    
    public void initialize () {
        
        this.commands.initialize();
        this.trades.initialize();
        this.recipeTypes.initialize();
        this.ingredients.initialize();
        this.registries.initialize();
        this.lootConditions.initialize();
        
        this.blocks.initialize();
        this.items.initialize();
        this.tileEntities.initialize();
        this.recipeSerializers.initialize();
        this.containerTypes.initialize();
        this.entityTypes.initialize();
        this.paintings.initialize();
        this.effects.initialize();
        this.potions.initialize();
        this.enchantments.initialize();
        this.lootModifiers.initialize();
    }
    
    private void generateBlockItem (GameRegistryHelper<Block> registry, Block block) {
        
        final Item.Properties itemProps = block instanceof IBookshelfBlock ? ((IBookshelfBlock) block).getItemBlockProperties() : new Item.Properties();
        
        if (itemProps != null) {
            
            final Item item = new BlockItem(block, itemProps);
            this.items.register(item, registry.getId(block));
        }
    }
}
