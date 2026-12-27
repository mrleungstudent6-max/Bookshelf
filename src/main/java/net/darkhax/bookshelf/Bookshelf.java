/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf;

import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.darkhax.bookshelf.command.ArgumentTypeLootTable;
import net.darkhax.bookshelf.command.ArgumentTypeMod;
import net.darkhax.bookshelf.crafting.block.BlockIngredient;
import net.darkhax.bookshelf.crafting.block.BlockIngredientAny;
import net.darkhax.bookshelf.crafting.block.BlockIngredientCheckBlock;
import net.darkhax.bookshelf.crafting.block.BlockIngredientCheckState;
import net.darkhax.bookshelf.crafting.block.BlockIngredientCheckTag;
import net.darkhax.bookshelf.crafting.block.BlockIngredientTestState;
import net.darkhax.bookshelf.crafting.item.IngredientCompound;
import net.darkhax.bookshelf.crafting.item.IngredientEnchantmentType;
import net.darkhax.bookshelf.crafting.item.IngredientModid;
import net.darkhax.bookshelf.crafting.item.IngredientNBT;
import net.darkhax.bookshelf.crafting.item.IngredientPotion;
import net.darkhax.bookshelf.crafting.item.IngredientToolType;
import net.darkhax.bookshelf.crafting.predicate.ItemPredicateIngredient;
import net.darkhax.bookshelf.crafting.predicate.ItemPredicateModid;
import net.darkhax.bookshelf.crafting.predicate.ItemPredicates;
import net.darkhax.bookshelf.crafting.recipes.ShapedRecipeDamaging;
import net.darkhax.bookshelf.crafting.recipes.ShapelessRecipeDamage;
import net.darkhax.bookshelf.crafting.recipes.smithing.SmithingRecipeEnchantment;
import net.darkhax.bookshelf.crafting.recipes.smithing.SmithingRecipeFont;
import net.darkhax.bookshelf.crafting.recipes.smithing.SmithingRecipeRepairCost;
import net.darkhax.bookshelf.internal.command.ArgumentTypeHandOutput;
import net.darkhax.bookshelf.internal.command.CommandDoctor;
import net.darkhax.bookshelf.internal.command.CommandHand;
import net.darkhax.bookshelf.internal.command.CommandLoot;
import net.darkhax.bookshelf.internal.command.CommandLootChest;
import net.darkhax.bookshelf.internal.command.CommandTranslate;
import net.darkhax.bookshelf.loot.condition.CheckBiomeTag;
import net.darkhax.bookshelf.loot.condition.CheckDimensionId;
import net.darkhax.bookshelf.loot.condition.CheckEnchantability;
import net.darkhax.bookshelf.loot.condition.CheckEnergy;
import net.darkhax.bookshelf.loot.condition.CheckHarvestLevel;
import net.darkhax.bookshelf.loot.condition.CheckItem;
import net.darkhax.bookshelf.loot.condition.CheckPower;
import net.darkhax.bookshelf.loot.condition.CheckRaid;
import net.darkhax.bookshelf.loot.condition.CheckRarity;
import net.darkhax.bookshelf.loot.condition.CheckSlimeChunk;
import net.darkhax.bookshelf.loot.condition.CheckStructure;
import net.darkhax.bookshelf.loot.condition.CheckVillage;
import net.darkhax.bookshelf.loot.condition.EntityIsMob;
import net.darkhax.bookshelf.loot.modifier.LootModifierManager;
import net.darkhax.bookshelf.loot.modifier.ModifierAddItem;
import net.darkhax.bookshelf.loot.modifier.ModifierClear;
import net.darkhax.bookshelf.loot.modifier.ModifierConvert;
import net.darkhax.bookshelf.loot.modifier.ModifierRecipe;
import net.darkhax.bookshelf.loot.modifier.ModifierSilkTouch;
import net.darkhax.bookshelf.registry.RegistryHelper;
import net.darkhax.bookshelf.supporters.SupporterHandler;
import net.darkhax.bookshelf.util.PlayerUtils;
import net.darkhax.bookshelf.util.ServerUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v1.CommandRegistrationCallback;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.tool.attribute.v1.FabricToolTags;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.synchronization.EmptyArgumentSerializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

public final class Bookshelf implements ModInitializer {
    
    public static Bookshelf instance;
    
    // System Constants
    public static final Random RANDOM = new Random();
    
    public static final String NEW_LINE = System.getProperty("line.separator");
    
    // Mod Constants
    public static final String MOD_ID = "bookshelf";
    
    public static final String MOD_NAME = "Bookshelf";
    
    public static final Logger LOG = LogManager.getLogger(MOD_NAME);
    
    private final RegistryHelper registry = new RegistryHelper(MOD_ID, LOG);
    
    public final LootItemConditionType conditionIsMob;
    public final LootItemConditionType conditionCheckVillage;
    public final LootItemConditionType conditionCheckStructure;
    public final LootItemConditionType conditionCheckSlimeChunk;
    public final LootItemConditionType conditionCheckRarity;
    public final LootItemConditionType conditionCheckRaid;
    public final LootItemConditionType conditionCheckPower;
    public final LootItemConditionType conditionCheckItem;
    public final LootItemConditionType conditionCheckHarvestLevel;
    public final LootItemConditionType conditionCheckEnergy;
    public final LootItemConditionType conditionCheckEnchantability;
    public final LootItemConditionType conditionCheckBiomeTag;
    public final LootItemConditionType conditionCheckDimension;
    
    public Bookshelf() {
        
        instance = this;
        
        // Commands
        CommandRegistrationCallback.EVENT.register( (dispatcher, dedicated) -> this.registerCommands(dispatcher));
        
        // Command arguments
        this.registry.commands.registerCommandArgument("hand", ArgumentTypeHandOutput.class, new ArgumentTypeHandOutput.Serialzier());
        this.registry.commands.registerCommandArgument("mod", ArgumentTypeMod.class, new EmptyArgumentSerializer<>( () -> ArgumentTypeMod.INSTACE));
        this.registry.commands.registerCommandArgument("loot", ArgumentTypeLootTable.class, new EmptyArgumentSerializer<>( () -> ArgumentTypeLootTable.INSTACE));
        
        // Loot Modifier
        this.registry.lootModifiers.register(ModifierClear.SERIALIZER, "clear");
        this.registry.lootModifiers.register(ModifierSilkTouch.SERIALIZER, "silk_touch");
        this.registry.lootModifiers.register(ModifierConvert.SERIALIZER, "convert");
        this.registry.lootModifiers.register(ModifierRecipe.CRAFTING, "crafting");
        this.registry.lootModifiers.register(ModifierRecipe.SMELTING, "smelting");
        this.registry.lootModifiers.register(ModifierRecipe.BLASTING, "blasting");
        this.registry.lootModifiers.register(ModifierRecipe.SMOKING, "smoking");
        this.registry.lootModifiers.register(ModifierRecipe.CAMPFIRE, "campfire_cooking");
        this.registry.lootModifiers.register(ModifierRecipe.STONECUT, "stonecutting");
        this.registry.lootModifiers.register(ModifierRecipe.SMITHING, "smithing");
        this.registry.lootModifiers.register(ModifierAddItem.SERIALIZER, "add_item");
        
        // Loot Conditions
        this.conditionIsMob = this.registry.lootConditions.register(EntityIsMob.SERIALIZER, "is_mob");
        this.conditionCheckVillage = this.registry.lootConditions.register(CheckVillage.SERIALIZER, "check_village");
        this.conditionCheckStructure = this.registry.lootConditions.register(CheckStructure.SERIALIZER, "check_structure");
        this.conditionCheckSlimeChunk = this.registry.lootConditions.register(CheckSlimeChunk.SERIALIZER, "slime_chunk");
        this.conditionCheckRarity = this.registry.lootConditions.register(CheckRarity.SERIALIZER, "check_rarity");
        this.conditionCheckRaid = this.registry.lootConditions.register(CheckRaid.SERIALIZER, "check_raid");
        this.conditionCheckPower = this.registry.lootConditions.register(CheckPower.SERIALIZER, "check_power");
        this.conditionCheckItem = this.registry.lootConditions.register(CheckItem.SERIALIZER, "check_item");
        this.conditionCheckHarvestLevel = this.registry.lootConditions.register(CheckHarvestLevel.SERIALIZER, "check_harvest_level");
        this.conditionCheckEnergy = this.registry.lootConditions.register(CheckEnergy.SERIALIZER, "check_forge_energy");
        this.conditionCheckEnchantability = this.registry.lootConditions.register(CheckEnchantability.SERIALIZER, "check_enchantability");
        this.conditionCheckBiomeTag = this.registry.lootConditions.register(CheckBiomeTag.SERIALIZER, "check_biome_tag");
        this.conditionCheckDimension = this.registry.lootConditions.register(CheckDimensionId.SERIALIZER, "check_dimension");
        
        // Item Predicates
        ItemPredicates.register(new ResourceLocation("bookshelf", "modid"), ItemPredicateModid::fromJson);
        ItemPredicates.register(new ResourceLocation("bookshelf", "ingredient"), ItemPredicateIngredient::fromJson);
        
        // Recipe Serializers
        this.registry.recipeSerializers.register(ShapedRecipeDamaging.SERIALIZER, "crafting_shaped_with_damage");
        this.registry.recipeSerializers.register(ShapelessRecipeDamage.SERIALIZER, "crafting_shapeless_with_damage");
        this.registry.recipeSerializers.register(SmithingRecipeFont.SERIALIZER, "smithing_font");
        this.registry.recipeSerializers.register(SmithingRecipeRepairCost.SERIALIZER, "smithing_repair_cost");
        this.registry.recipeSerializers.register(SmithingRecipeEnchantment.SERIALIZER, "smithing_enchant");
        
        // Ingredients
        this.registry.ingredients.register("potion", IngredientPotion.SERIALIZER);
        this.registry.ingredients.register("compound", IngredientCompound.SERIALIZER);
        this.registry.ingredients.register("nbt", IngredientNBT.SERIALIZER);
        this.registry.ingredients.register("modid", IngredientModid.SERIALIZER);
        this.registry.ingredients.register("any_axe", IngredientToolType.create(i -> i instanceof AxeItem, FabricToolTags.AXES));
        this.registry.ingredients.register("any_hoe", IngredientToolType.create(i -> i instanceof HoeItem, FabricToolTags.HOES));
        this.registry.ingredients.register("any_pickaxe", IngredientToolType.create(i -> i instanceof PickaxeItem, FabricToolTags.PICKAXES));
        this.registry.ingredients.register("any_shovel", IngredientToolType.create(i -> i instanceof ShovelItem, FabricToolTags.SHOVELS));
        this.registry.ingredients.register("any_sword", IngredientToolType.create(i -> i instanceof SwordItem, FabricToolTags.SWORDS));
        this.registry.ingredients.register("any_shear", IngredientToolType.create(i -> i instanceof ShearsItem, null));
        
        this.registry.ingredients.register("enchant_armor", IngredientEnchantmentType.create(EnchantmentCategory.ARMOR));
        this.registry.ingredients.register("enchant_armor_feet", IngredientEnchantmentType.create(EnchantmentCategory.ARMOR_FEET));
        this.registry.ingredients.register("enchant_armor_legs", IngredientEnchantmentType.create(EnchantmentCategory.ARMOR_LEGS));
        this.registry.ingredients.register("enchant_armor_chest", IngredientEnchantmentType.create(EnchantmentCategory.ARMOR_CHEST));
        this.registry.ingredients.register("enchant_armor_head", IngredientEnchantmentType.create(EnchantmentCategory.ARMOR_HEAD));
        this.registry.ingredients.register("enchant_weapon", IngredientEnchantmentType.create(EnchantmentCategory.WEAPON));
        this.registry.ingredients.register("enchant_digger", IngredientEnchantmentType.create(EnchantmentCategory.DIGGER));
        this.registry.ingredients.register("enchant_fishing_rod", IngredientEnchantmentType.create(EnchantmentCategory.FISHING_ROD));
        this.registry.ingredients.register("enchant_trident", IngredientEnchantmentType.create(EnchantmentCategory.TRIDENT));
        this.registry.ingredients.register("enchant_breakable", IngredientEnchantmentType.create(EnchantmentCategory.BREAKABLE));
        this.registry.ingredients.register("enchant_bow", IngredientEnchantmentType.create(EnchantmentCategory.BOW));
        this.registry.ingredients.register("enchant_wearable", IngredientEnchantmentType.create(EnchantmentCategory.WEARABLE));
        this.registry.ingredients.register("enchant_crossbow", IngredientEnchantmentType.create(EnchantmentCategory.CROSSBOW));
        this.registry.ingredients.register("enchant_vanishable", IngredientEnchantmentType.create(EnchantmentCategory.VANISHABLE));
        
        // Block Ingredients
        BlockIngredient.register(BlockIngredientAny.SERIALIZER, BlockIngredientAny.ID);
        BlockIngredient.register(BlockIngredientCheckState.SERIALIZER, BlockIngredientCheckState.ID);
        BlockIngredient.register(BlockIngredientCheckBlock.SERIALIZER, BlockIngredientCheckBlock.ID);
        BlockIngredient.register(BlockIngredientCheckTag.SERIALIZER, BlockIngredientCheckTag.ID);
        BlockIngredient.register(BlockIngredientTestState.SERIALIZER, BlockIngredientTestState.ID);
        
    }
    
    @Override
    public void onInitialize () {
        
        ServerUtils.init();
        PlayerUtils.init();
        this.registry.initialize();
        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(LootModifierManager.INSTANCE);
        SupporterHandler.init();
    }
    
    private void registerCommands (CommandDispatcher<CommandSourceStack> dispatcher) {
        
        final LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal("bookshelf");
        new CommandHand(root);
        root.then(CommandDoctor.build());
        root.then(CommandLoot.build());
        new CommandTranslate(root);
        new CommandLootChest(root);
        
        dispatcher.register(root);
    }
}
