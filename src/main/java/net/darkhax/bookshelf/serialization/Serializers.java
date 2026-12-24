package net.darkhax.bookshelf.serialization;

import java.util.UUID;

import com.mojang.math.Vector3f;

import net.darkhax.bookshelf.block.DisplayableBlockState;
import net.darkhax.bookshelf.crafting.block.BlockIngredient;
import net.fabricmc.fabric.api.tag.TagRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.StatType;
import net.minecraft.tags.Tag.Named;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.decoration.Motive;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.Vec3;

public class Serializers {
    
    public static final ISerializer<Boolean> BOOLEAN = SerializerBoolean.SERIALIZER;
    public static final ISerializer<Byte> BYTE = SerializerByte.SERIALIZER;
    public static final ISerializer<Short> SHORT = SerializerShort.SERIALIZER;
    public static final ISerializer<Integer> INT = SerializerInteger.SERIALIZER;
    public static final ISerializer<Long> LONG = SerializerLong.SERIALIZER;
    public static final ISerializer<Float> FLOAT = SerializerFloat.SERIALIZER;
    public static final ISerializer<Double> DOUBLE = SerializerDouble.SERIALIZER;
    public static final ISerializer<String> STRING = SerializerString.SERIALIZER;
    public static final ISerializer<UUID> UUID = SerializerUUID.SERIALIZER;
    public static final ISerializer<Component> TEXT = SerializerText.SERIALIZER;
    public static final ISerializer<ResourceLocation> RESOURCE_LOCATION = SerializerResourceLocation.SERIALIZER;
    public static final ISerializer<EnchantmentInstance> ENCHANTMENT_DATA = SerializerEnchantmentData.SERIALIZER;
    public static final ISerializer<BlockState> BLOCK_STATE = SerializerBlockState.SERIALIZER;
    public static final ISerializer<Ingredient> INGREDIENT = SerializerIngredient.SERIALIZER;
    public static final ISerializer<CompoundTag> NBT = SerializerNBT.SERIALIZER;
    public static final ISerializer<ItemStack> ITEMSTACK = SerializerItemStack.SERIALIZER;
    public static final ISerializer<Vector3f> VEC3F = SerializerVec3f.SERIALIZER;
    public static final ISerializer<Vec3> VEC3D = SerializerVec3d.SERIALIZER;
    public static final ISerializer<DisplayableBlockState> DISPLAY_STATE = DisplayableBlockState.SERIALIZER;
    public static final ISerializer<BlockIngredient> BLOCK_INGREDIENT = BlockIngredientSerializer.SERIALIZER;
    
    public static final ISerializer<Named<Block>> BLOCK_TAG = new SerializerINamedTag<>(id -> (Named<Block>) TagRegistry.block(id));
    public static final ISerializer<Named<Item>> ITEM_TAG = new SerializerINamedTag<>(id -> (Named<Item>) TagRegistry.item(id));
    public static final ISerializer<Named<EntityType<?>>> ENTITY_TAG = new SerializerINamedTag<>(id -> (Named<EntityType<?>>) TagRegistry.entityType(id));
    public static final ISerializer<Named<Fluid>> FLUID_TAG = new SerializerINamedTag<>(id -> (Named<Fluid>) TagRegistry.fluid(id));
    
    public static final ISerializer<Block> BLOCK = new SerializerGameRegistry<>(Registry.BLOCK);
    public static final ISerializer<Fluid> FLUID = new SerializerGameRegistry<>(Registry.FLUID);
    public static final ISerializer<Item> ITEM = new SerializerGameRegistry<>(Registry.ITEM);
    public static final ISerializer<MobEffect> EFFECT = new SerializerGameRegistry<>(Registry.MOB_EFFECT);
    public static final ISerializer<SoundEvent> SOUND = new SerializerGameRegistry<>(Registry.SOUND_EVENT);
    public static final ISerializer<Potion> POTION = new SerializerGameRegistry<>(Registry.POTION);
    public static final ISerializer<Enchantment> ENCHANTMENT = new SerializerGameRegistry<>(Registry.ENCHANTMENT);
    public static final ISerializer<EntityType<?>> ENTITY = new SerializerGameRegistry<>(Registry.ENTITY_TYPE);
    public static final ISerializer<BlockEntityType<?>> TILE_ENTITY = new SerializerGameRegistry<>(Registry.BLOCK_ENTITY_TYPE);
    public static final ISerializer<ParticleType<?>> PARTICLE = new SerializerGameRegistry<>(Registry.PARTICLE_TYPE);
    public static final ISerializer<MenuType<?>> CONTAINER = new SerializerGameRegistry<>(Registry.MENU);
    public static final ISerializer<Motive> PAINTING = new SerializerGameRegistry<>(Registry.MOTIVE);
    public static final ISerializer<RecipeSerializer<?>> RECIPE_SERIALIZER = new SerializerGameRegistry<>(Registry.RECIPE_SERIALIZER);
    public static final ISerializer<Attribute> ATTRIBUTE = new SerializerGameRegistry<>(Registry.ATTRIBUTE);
    public static final ISerializer<StatType<?>> STAT = new SerializerGameRegistry<>(Registry.STAT_TYPE);
    public static final ISerializer<VillagerProfession> PROFESSION = new SerializerGameRegistry<>(Registry.VILLAGER_PROFESSION);
    public static final ISerializer<PoiType> POINT_OF_INTEREST = new SerializerGameRegistry<>(Registry.POINT_OF_INTEREST_TYPE);
}
