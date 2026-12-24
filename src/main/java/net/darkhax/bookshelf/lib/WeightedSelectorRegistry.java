/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.lib;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.darkhax.bookshelf.Bookshelf;
import net.minecraft.resources.ResourceLocation;

/**
 * This class combines the weighted random selector class with some of the features of a
 * registry. This hybrid enforces that all entries have an ID, and allows
 * entries to be retrieved accurately using it.
 */
public class WeightedSelectorRegistry<T> extends WeightedSelector<T> {
    
    /**
     * This map is used to hold an ID to value reference for all entries in the weighted
     * selector.
     */
    private final Map<ResourceLocation, T> REGISTRY = new HashMap<>();
    
    private final Map<T, ResourceLocation> IDS = new IdentityHashMap<>();
    
    /**
     * Adds an entry and sets it's registry id/name at the same time.
     *
     * @param value The entry to register.
     * @param weight The weight of the entry.
     * @param id The id of the entry.
     * @return Whether or not the entry was added successfully.
     */
    public boolean addEntry (T value, int weight, String id) {
        
        this.IDS.put(value, new ResourceLocation(id));
        return this.addEntry(value, weight);
    }
    
    /**
     * Gets an entry using it's registry id/name.
     *
     * @param id The registry id/name for the entry you want.
     * @return If the entry was found, you will get it. Otherwise you get null.
     */
    public T getValue (ResourceLocation id) {
        
        return this.REGISTRY.get(id);
    }
    
    @Override
    public boolean addEntry (T value, int weight) {
        
        // Prevent invalid registry attempts.
        if (this.IDS.get(value) == null) {
            
            Bookshelf.LOG.warn("Attempted to register an item without setting it's ID! This is not allowed.");
            return false;
        }
        
        final boolean added = super.addEntry(value, weight);
        
        // If added successfully, store in backup map.
        if (added) {
            this.REGISTRY.put(this.IDS.get(value), value);
        }
        
        return added;
    }
    
    @Override
    public boolean removeEntry (WeightedEntry<T> entry) {
        
        final boolean removed = super.removeEntry(entry);
        
        // If removed successfully remove from backup map.
        if (removed) {
            this.REGISTRY.remove(this.IDS.remove(entry.getEntry()));
        }
        
        return removed;
    }
}
