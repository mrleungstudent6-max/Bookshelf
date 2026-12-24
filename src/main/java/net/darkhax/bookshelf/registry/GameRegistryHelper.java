package net.darkhax.bookshelf.registry;

import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

import javax.annotation.Nullable;

import org.apache.logging.log4j.Logger;

import net.darkhax.bookshelf.util.MathsUtils;
import net.minecraft.core.NonNullList;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;

/**
 * Collects entries for a game registry and registers all of them when the helper is
 * initialized. This is the Fabric version of the ForgeRegistryHelper.
 *
 * @param <T> The type of entry held by the registry.
 */
public class GameRegistryHelper<T> {
    
    private final Logger logger;
    private final String ownerId;
    private final String typeName;
    private final Registry<T> registry;
    
    private final Map<ResourceLocation, Supplier<? extends T>> valueSuppliers = new LinkedHashMap<>();
    private final Map<T, ResourceLocation> ids = new IdentityHashMap<>();
    private final NonNullList<T> values = NonNullList.create();
    private final List<BiConsumer<GameRegistryHelper<T>, T>> registerListeners = NonNullList.create();
    private final List<BiConsumer<GameRegistryHelper<T>, Registry<T>>> registryListeners = NonNullList.create();
    
    private boolean initialized = false;
    private boolean registered = false;
    
    public GameRegistryHelper(Logger logger, String ownerId, String typeName, Registry<T> registry) {
        
        this.logger = logger;
        this.ownerId = ownerId;
        this.typeName = typeName;
        this.registry = registry;
    }
    
    /**
     * Registers all the entries that have been added to this helper.
     *
     * @return Whether or not there was anything to register.
     */
    public boolean initialize () {
        
        if (this.initialized) {
            
            throw new IllegalStateException("The " + this.typeName + " registry helper has already been initialized.");
        }
        
        this.initialized = true;
        
        if (this.valueSuppliers.isEmpty()) {
            
            this.registered = true;
            this.logger.debug("Skipping initialization of {} registry helper. No values detected.", this.typeName);
            return false;
        }
        
        final long startTime = System.nanoTime();
        
        for (final Entry<ResourceLocation, Supplier<? extends T>> entry : this.valueSuppliers.entrySet()) {
            
            final T value = entry.getValue().get();
            
            if (value != null) {
                
                Registry.register(this.registry, entry.getKey(), value);
                this.ids.put(value, entry.getKey());
                this.values.add(value);
                this.logger.debug("Registered {} entry \"{}\" as type {}.", this.typeName, entry.getKey(), value.getClass().getName());
            }
        }
        
        final long endTime = System.nanoTime();
        this.registered = true;
        this.registryListeners.forEach(listener -> listener.accept(this, this.registry));
        this.logger.info("Registered {} {} entries in {}ms.", this.values.size(), this.typeName, MathsUtils.DECIMAL_2.format((endTime - startTime) / 1000000f));
        return true;
    }
    
    /**
     * Adds a value to be registered using the ID of the owning mod.
     *
     * @param value The value to register.
     * @param identifier The path of the ID to register the value with.
     * @return The value that was provided.
     */
    public <V extends T> V register (V value, String identifier) {
        
        return this.register(value, new ResourceLocation(this.ownerId, identifier));
    }
    
    /**
     * Adds a value to be registered.
     *
     * @param value The value to register.
     * @param identifier The ID to register the value with.
     * @return The value that was provided.
     */
    public <V extends T> V register (V value, ResourceLocation identifier) {
        
        this.register(identifier, () -> value);
        this.ids.put(value, identifier);
        this.registerListeners.forEach(listener -> listener.accept(this, value));
        return value;
    }
    
    /**
     * Adds a value that will be created when the registry helper is initialized.
     *
     * @param identifier The ID to register the value with.
     * @param value A supplier that creates the value. Null values are skipped.
     */
    public void register (ResourceLocation identifier, Supplier<? extends T> value) {
        
        if (this.hasInitialized()) {
            
            throw new IllegalStateException("The " + this.typeName + " registry helper has already been initialized. New values can not be added.");
        }
        
        if (this.valueSuppliers.putIfAbsent(identifier, value) != null) {
            
            throw new IllegalStateException("Attempted to register " + this.typeName + " with a duplicate ID: " + identifier);
        }
    }
    
    /**
     * Gets the ID that a value was added to this helper with. This works before the value has
     * been added to the game registry.
     *
     * @param value The value to look up.
     * @return The ID of the value, or null if the value did not come from this helper.
     */
    @Nullable
    public ResourceLocation getId (T value) {
        
        return this.ids.get(value);
    }
    
    /**
     * Gets all the values that have been registered by this helper.
     *
     * @return The registered values.
     */
    public Collection<T> getValues () {
        
        if (!this.hasRegistered()) {
            
            throw new IllegalStateException("A mod tried to access the values of a registry before they had been registered!");
        }
        
        return Collections.unmodifiableCollection(this.values);
    }
    
    public boolean hasInitialized () {
        
        return this.initialized;
    }
    
    public boolean hasRegistered () {
        
        return this.registered;
    }
    
    /**
     * Adds a listener that is notified when a value is added to the helper.
     *
     * @param listener The listener to add.
     */
    public void addRegisterListener (BiConsumer<GameRegistryHelper<T>, T> listener) {
        
        this.registerListeners.add(listener);
    }
    
    /**
     * Adds a listener that is notified after the values were added to the game registry.
     *
     * @param listener The listener to add.
     */
    public void addRegistryListener (BiConsumer<GameRegistryHelper<T>, Registry<T>> listener) {
        
        this.registryListeners.add(listener);
    }
}
