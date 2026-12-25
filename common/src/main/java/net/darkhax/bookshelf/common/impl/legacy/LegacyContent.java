package net.darkhax.bookshelf.common.impl.legacy;

import com.mojang.brigadier.arguments.ArgumentType;
import net.darkhax.bookshelf.common.api.registry.ContentProvider;
import net.darkhax.bookshelf.common.api.registry.IContentProvider;
import net.darkhax.bookshelf.common.api.registry.RegistrationContext;
import net.darkhax.bookshelf.common.api.registry.register.ArgumentRegister;
import net.darkhax.bookshelf.common.api.registry.register.ItemComponentRegister;
import net.darkhax.bookshelf.common.api.registry.register.MenuRegister;
import net.darkhax.bookshelf.common.api.registry.register.Register;
import net.darkhax.bookshelf.common.api.registry.register.RegisterCatVariant;
import net.darkhax.bookshelf.common.api.registry.register.RegisterItem;
import net.darkhax.bookshelf.common.api.registry.register.RegisterParticleTypes;
import net.darkhax.bookshelf.common.api.registry.register.RegisterPotPatterns;
import net.darkhax.bookshelf.common.api.registry.register.RegisterRecipeType;
import net.darkhax.bookshelf.common.api.service.Services;
import net.darkhax.bookshelf.common.impl.recipe.RecipeTypeImpl;
import net.darkhax.bookshelf.common.mixin.access.commands.AccessorArgumentTypeInfos;
import net.darkhax.bookshelf.common.mixin.access.particles.AccessSimpleParticleType;
import net.minecraft.commands.synchronization.ArgumentTypeInfo;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.animal.CatVariant;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.DecoratedPotPattern;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.functions.LootItemFunctionType;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;

/**
 * Loads content from mods that were built for the content provider system that Bookshelf used before it was replaced by
 * {@link ContentProvider}. The official Forge builds of Bookshelf never received the new system, and older versions of
 * Fabric and NeoForge mods also use the old one.
 */
public final class LegacyContent {

    /**
     * Registers all legacy content that belongs to a built-in registry. The old system registered content while the
     * vanilla registries were being populated, and some mods rely on their content existing before mods are constructed.
     * This must be invoked after vanilla has registered its content, and before the registries are frozen. Registries
     * are processed one at a time for all mods, starting with those that others are likely to depend on.
     */
    public static void registerBuiltInContent() {
        forEach(provider -> provider.registerAttributes(register(provider, BuiltInRegistries.ATTRIBUTE)));
        forEach(provider -> provider.registerMobEffects(register(provider, BuiltInRegistries.MOB_EFFECT)));
        forEach(provider -> provider.registerItemComponents(new ComponentRegister(provider.contentNamespace())));
        forEach(provider -> provider.registerParticleTypes(new RegisterParticleTypes(provider.contentNamespace(), (id, ignoreLimit) -> {
            final SimpleParticleType type = Registry.register(BuiltInRegistries.PARTICLE_TYPE, id, AccessSimpleParticleType.init(ignoreLimit));
            return () -> type;
        })));
        forEach(provider -> provider.registerBlocks(register(provider, BuiltInRegistries.BLOCK)));
        forEach(provider -> provider.registerEntities(new Register<>(provider.contentNamespace(), (id, builder) -> Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(id.toString())))));
        forEach(LegacyContent::registerItems);
        forEach(provider -> provider.registerBlockEntities(new Register<>(provider.contentNamespace(), (id, builder) -> Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, builder.build(null)))));
        forEach(provider -> provider.registerPotions(register(provider, BuiltInRegistries.POTION)));
        forEach(provider -> provider.registerCatVariants(new RegisterCatVariant(provider.contentNamespace(), (key, texture) -> Registry.register(BuiltInRegistries.CAT_VARIANT, key, new CatVariant(texture)))));
        forEach(LegacyContent::registerPotPatterns);
        forEach(provider -> provider.registerMenus(new MenuRegister(provider.contentNamespace())));
        forEach(provider -> provider.registerRecipeTypes(new RegisterRecipeType(provider.contentNamespace(), id -> Registry.register(BuiltInRegistries.RECIPE_TYPE, id, new RecipeTypeImpl<>(id)))));
        forEach(provider -> provider.registerRecipeSerializers(register(provider, BuiltInRegistries.RECIPE_SERIALIZER)));
        forEach(provider -> provider.registerLootConditions(new Register<>(provider.contentNamespace(), (id, codec) -> Registry.register(BuiltInRegistries.LOOT_CONDITION_TYPE, id, new LootItemConditionType(codec)))));
        forEach(provider -> provider.registerLootFunctions(new Register<>(provider.contentNamespace(), (id, codec) -> Registry.register(BuiltInRegistries.LOOT_FUNCTION_TYPE, id, new LootItemFunctionType<>(codec)))));
        forEach(provider -> provider.registerLootEntryType(new Register<>(provider.contentNamespace(), (id, codec) -> Registry.register(BuiltInRegistries.LOOT_POOL_ENTRY_TYPE, id, new LootPoolEntryType(codec)))));
        forEach(provider -> provider.registerCriteriaTriggers(register(provider, BuiltInRegistries.TRIGGER_TYPES)));
        forEach(provider -> provider.registerItemSubPredicates(register(provider, BuiltInRegistries.ITEM_SUB_PREDICATE_TYPE)));
        forEach(provider -> provider.registerCommandArguments(new CommandArgumentRegister(provider.contentNamespace())));
    }

    private static void forEach(Consumer<IContentProvider> action) {
        for (IContentProvider provider : Services.CONTENT_PROVIDERS.get()) {
            try {
                action.accept(provider);
            }
            catch (Throwable e) {
                // Registry errors rarely mention the mod that caused them.
                throw new IllegalStateException("Failed to register content for '" + provider.contentNamespace() + "' using " + provider.getClass().getName() + ".", e);
            }
        }
    }

    private static <T> Register<T> register(IContentProvider provider, Registry<T> registry) {
        return new Register<>(provider.contentNamespace(), (id, value) -> Registry.register(registry, id, value));
    }

    @SuppressWarnings("deprecation")
    private static void registerItems(IContentProvider provider) {
        provider.registerItems(new Register<>(provider.contentNamespace(), Items::registerItem));
        provider.registerItems(new RegisterItem(provider.contentNamespace(), Items::registerItem));
    }

    private static void registerPotPatterns(IContentProvider provider) {
        final Map<Item, ResourceKey<DecoratedPotPattern>> itemPatterns = new HashMap<>();
        provider.registerPotPatterns(new RegisterPotPatterns(provider.contentNamespace(), itemPatterns, (id, key) -> Registry.register(BuiltInRegistries.DECORATED_POT_PATTERN, key, new DecoratedPotPattern(id))));
        final RegistrationContext context = new RegistrationContext(provider.contentNamespace());
        itemPatterns.forEach(context::addPotPatternItem);
    }

    // Lambda expressions can not implement methods that have type parameters.
    private record ComponentRegister(String owner) implements ItemComponentRegister {

        @Override
        public <T> void accept(String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
            this.accept(ResourceLocation.fromNamespaceAndPath(this.owner, name), builder);
        }

        @Override
        public <T> void accept(ResourceLocation id, UnaryOperator<DataComponentType.Builder<T>> builder) {
            Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id, builder.apply(DataComponentType.builder()).build());
        }
    }

    private record CommandArgumentRegister(String owner) implements ArgumentRegister {

        @Override
        @SuppressWarnings({"rawtypes", "unchecked"})
        public <A extends ArgumentType<?>, T extends ArgumentTypeInfo.Template<A>> void accept(String id, Class argumentClass, ArgumentTypeInfo<A, T> info) {
            Registry.register(BuiltInRegistries.COMMAND_ARGUMENT_TYPE, ResourceLocation.fromNamespaceAndPath(this.owner, id), info);
            AccessorArgumentTypeInfos.bookshelf$byClass().put(argumentClass, info);
        }
    }

    private LegacyContent() {
    }
}
