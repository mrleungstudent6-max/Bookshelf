package net.darkhax.bookshelf.lib;

import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

import javax.annotation.Nullable;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/**
 * Describes biomes using simple types like HOT or FOREST. The types and the data for vanilla
 * biomes are the same as the BiomeDictionary from Minecraft Forge, which is available under the
 * GNU Lesser General Public License version 2.1.
 */
public final class BiomeDictionary {
    
    private static final Map<ResourceKey<Biome>, Set<Type>> BIOMES = new ConcurrentHashMap<>();
    
    private BiomeDictionary() {
        
    }
    
    /**
     * Adds types to a biome. Mods can use this to describe their own biomes.
     */
    public static void addTypes (ResourceKey<Biome> biome, Type... types) {
        
        final Set<Type> biomeTypes = BIOMES.computeIfAbsent(biome, key -> ConcurrentHashMap.newKeySet());
        biomeTypes.addAll(Arrays.asList(types));
        
        if (biomeTypes.contains(Type.OCEAN) || biomeTypes.contains(Type.RIVER)) {
            
            biomeTypes.add(Type.WATER);
        }
    }
    
    /**
     * Gets all the types that have been added to a biome.
     */
    public static Set<Type> getTypes (ResourceKey<Biome> biome) {
        
        return Collections.unmodifiableSet(BIOMES.getOrDefault(biome, Collections.emptySet()));
    }
    
    /**
     * Gets all the biomes that have been given a type.
     */
    public static Set<ResourceKey<Biome>> getBiomes (Type type) {
        
        final Set<ResourceKey<Biome>> found = new HashSet<>();
        BIOMES.forEach( (biome, types) -> {
            
            if (types.contains(type)) {
                
                found.add(biome);
            }
        });
        return found;
    }
    
    public static boolean hasType (ResourceKey<Biome> biome, Type type) {
        
        return getTypes(biome).contains(type);
    }
    
    /**
     * Checks if a biome has a type. Biomes that nobody has described are matched using their
     * vanilla category instead.
     */
    public static boolean hasType (ResourceKey<Biome> key, Biome biome, Type type) {
        
        return BIOMES.containsKey(key) ? hasType(key, type) : type == Type.fromCategory(biome.getBiomeCategory());
    }
    
    /**
     * A type that can be used to describe a biome.
     */
    public static final class Type {
        
        private static final Map<String, Type> BY_NAME = Collections.synchronizedMap(new TreeMap<>());
        
        public static final Type HOT = getType("HOT");
        public static final Type COLD = getType("COLD");
        public static final Type SPARSE = getType("SPARSE");
        public static final Type DENSE = getType("DENSE");
        public static final Type WET = getType("WET");
        public static final Type DRY = getType("DRY");
        public static final Type SAVANNA = getType("SAVANNA");
        public static final Type CONIFEROUS = getType("CONIFEROUS");
        public static final Type JUNGLE = getType("JUNGLE");
        public static final Type SPOOKY = getType("SPOOKY");
        public static final Type DEAD = getType("DEAD");
        public static final Type LUSH = getType("LUSH");
        public static final Type MUSHROOM = getType("MUSHROOM");
        public static final Type MAGICAL = getType("MAGICAL");
        public static final Type RARE = getType("RARE");
        public static final Type PLATEAU = getType("PLATEAU");
        public static final Type MODIFIED = getType("MODIFIED");
        public static final Type OCEAN = getType("OCEAN");
        public static final Type RIVER = getType("RIVER");
        public static final Type WATER = getType("WATER");
        public static final Type MESA = getType("MESA");
        public static final Type FOREST = getType("FOREST");
        public static final Type PLAINS = getType("PLAINS");
        public static final Type MOUNTAIN = getType("MOUNTAIN");
        public static final Type HILLS = getType("HILLS");
        public static final Type SWAMP = getType("SWAMP");
        public static final Type SANDY = getType("SANDY");
        public static final Type SNOWY = getType("SNOWY");
        public static final Type WASTELAND = getType("WASTELAND");
        public static final Type BEACH = getType("BEACH");
        public static final Type VOID = getType("VOID");
        public static final Type OVERWORLD = getType("OVERWORLD");
        public static final Type NETHER = getType("NETHER");
        public static final Type END = getType("END");
        
        private final String name;
        
        private Type(String name) {
            
            this.name = name;
        }
        
        public String getName () {
            
            return this.name;
        }
        
        @Override
        public String toString () {
            
            return this.name;
        }
        
        /**
         * Gets a type by name. The type will be created if it does not exist yet.
         */
        public static Type getType (String name) {
            
            return BY_NAME.computeIfAbsent(name.toUpperCase(Locale.ROOT), Type::new);
        }
        
        public static Collection<Type> getAll () {
            
            return Collections.unmodifiableCollection(BY_NAME.values());
        }
        
        @Nullable
        public static Type fromCategory (Biome.BiomeCategory category) {
            
            switch (category) {
                
                case NONE:
                    return null;
                case THEEND:
                    return END;
                default:
                    return getType(category.name());
            }
        }
    }
    
    static {
        
        addTypes(Biomes.OCEAN, Type.OCEAN, Type.OVERWORLD);
        addTypes(Biomes.PLAINS, Type.PLAINS, Type.OVERWORLD);
        addTypes(Biomes.DESERT, Type.HOT, Type.DRY, Type.SANDY, Type.OVERWORLD);
        addTypes(Biomes.MOUNTAINS, Type.MOUNTAIN, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.FOREST, Type.FOREST, Type.OVERWORLD);
        addTypes(Biomes.TAIGA, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.OVERWORLD);
        addTypes(Biomes.SWAMP, Type.WET, Type.SWAMP, Type.OVERWORLD);
        addTypes(Biomes.RIVER, Type.RIVER, Type.OVERWORLD);
        addTypes(Biomes.NETHER_WASTES, Type.HOT, Type.DRY, Type.NETHER);
        addTypes(Biomes.THE_END, Type.COLD, Type.DRY, Type.END);
        addTypes(Biomes.FROZEN_OCEAN, Type.COLD, Type.OCEAN, Type.SNOWY, Type.OVERWORLD);
        addTypes(Biomes.FROZEN_RIVER, Type.COLD, Type.RIVER, Type.SNOWY, Type.OVERWORLD);
        addTypes(Biomes.SNOWY_TUNDRA, Type.COLD, Type.SNOWY, Type.WASTELAND, Type.OVERWORLD);
        addTypes(Biomes.SNOWY_MOUNTAINS, Type.COLD, Type.SNOWY, Type.MOUNTAIN, Type.OVERWORLD);
        addTypes(Biomes.MUSHROOM_FIELDS, Type.MUSHROOM, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.MUSHROOM_FIELD_SHORE, Type.MUSHROOM, Type.BEACH, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.BEACH, Type.BEACH, Type.OVERWORLD);
        addTypes(Biomes.DESERT_HILLS, Type.HOT, Type.DRY, Type.SANDY, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.WOODED_HILLS, Type.FOREST, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.TAIGA_HILLS, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.MOUNTAIN_EDGE, Type.MOUNTAIN, Type.OVERWORLD);
        addTypes(Biomes.JUNGLE, Type.HOT, Type.WET, Type.DENSE, Type.JUNGLE, Type.OVERWORLD);
        addTypes(Biomes.JUNGLE_HILLS, Type.HOT, Type.WET, Type.DENSE, Type.JUNGLE, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.JUNGLE_EDGE, Type.HOT, Type.WET, Type.JUNGLE, Type.FOREST, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.DEEP_OCEAN, Type.OCEAN, Type.OVERWORLD);
        addTypes(Biomes.STONE_SHORE, Type.BEACH, Type.OVERWORLD);
        addTypes(Biomes.SNOWY_BEACH, Type.COLD, Type.BEACH, Type.SNOWY, Type.OVERWORLD);
        addTypes(Biomes.BIRCH_FOREST, Type.FOREST, Type.OVERWORLD);
        addTypes(Biomes.BIRCH_FOREST_HILLS, Type.FOREST, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.DARK_FOREST, Type.SPOOKY, Type.DENSE, Type.FOREST, Type.OVERWORLD);
        addTypes(Biomes.SNOWY_TAIGA, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.SNOWY, Type.OVERWORLD);
        addTypes(Biomes.SNOWY_TAIGA_HILLS, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.SNOWY, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.GIANT_TREE_TAIGA, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.OVERWORLD);
        addTypes(Biomes.GIANT_TREE_TAIGA_HILLS, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.WOODED_MOUNTAINS, Type.MOUNTAIN, Type.FOREST, Type.SPARSE, Type.OVERWORLD);
        addTypes(Biomes.SAVANNA, Type.HOT, Type.SAVANNA, Type.PLAINS, Type.SPARSE, Type.OVERWORLD);
        addTypes(Biomes.SAVANNA_PLATEAU, Type.HOT, Type.SAVANNA, Type.PLAINS, Type.SPARSE, Type.RARE, Type.OVERWORLD, Type.PLATEAU);
        addTypes(Biomes.BADLANDS, Type.MESA, Type.SANDY, Type.DRY, Type.OVERWORLD);
        addTypes(Biomes.WOODED_BADLANDS_PLATEAU, Type.MESA, Type.SANDY, Type.DRY, Type.SPARSE, Type.OVERWORLD, Type.PLATEAU);
        addTypes(Biomes.BADLANDS_PLATEAU, Type.MESA, Type.SANDY, Type.DRY, Type.OVERWORLD, Type.PLATEAU);
        addTypes(Biomes.SMALL_END_ISLANDS, Type.END);
        addTypes(Biomes.END_MIDLANDS, Type.END);
        addTypes(Biomes.END_HIGHLANDS, Type.END);
        addTypes(Biomes.END_BARRENS, Type.END);
        addTypes(Biomes.WARM_OCEAN, Type.OCEAN, Type.HOT, Type.OVERWORLD);
        addTypes(Biomes.LUKEWARM_OCEAN, Type.OCEAN, Type.OVERWORLD);
        addTypes(Biomes.COLD_OCEAN, Type.OCEAN, Type.COLD, Type.OVERWORLD);
        addTypes(Biomes.DEEP_WARM_OCEAN, Type.OCEAN, Type.HOT, Type.OVERWORLD);
        addTypes(Biomes.DEEP_LUKEWARM_OCEAN, Type.OCEAN, Type.OVERWORLD);
        addTypes(Biomes.DEEP_COLD_OCEAN, Type.OCEAN, Type.COLD, Type.OVERWORLD);
        addTypes(Biomes.DEEP_FROZEN_OCEAN, Type.OCEAN, Type.COLD, Type.OVERWORLD);
        addTypes(Biomes.THE_VOID, Type.VOID);
        addTypes(Biomes.SUNFLOWER_PLAINS, Type.PLAINS, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.DESERT_LAKES, Type.HOT, Type.DRY, Type.SANDY, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.GRAVELLY_MOUNTAINS, Type.MOUNTAIN, Type.SPARSE, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.FLOWER_FOREST, Type.FOREST, Type.HILLS, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.TAIGA_MOUNTAINS, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.SWAMP_HILLS, Type.WET, Type.SWAMP, Type.HILLS, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.ICE_SPIKES, Type.COLD, Type.SNOWY, Type.HILLS, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.MODIFIED_JUNGLE, Type.HOT, Type.WET, Type.DENSE, Type.JUNGLE, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD, Type.MODIFIED);
        addTypes(Biomes.MODIFIED_JUNGLE_EDGE, Type.HOT, Type.SPARSE, Type.JUNGLE, Type.HILLS, Type.RARE, Type.OVERWORLD, Type.MODIFIED);
        addTypes(Biomes.TALL_BIRCH_FOREST, Type.FOREST, Type.DENSE, Type.HILLS, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.TALL_BIRCH_HILLS, Type.FOREST, Type.DENSE, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.DARK_FOREST_HILLS, Type.SPOOKY, Type.DENSE, Type.FOREST, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.SNOWY_TAIGA_MOUNTAINS, Type.COLD, Type.CONIFEROUS, Type.FOREST, Type.SNOWY, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.GIANT_SPRUCE_TAIGA, Type.DENSE, Type.FOREST, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.GIANT_SPRUCE_TAIGA_HILLS, Type.DENSE, Type.FOREST, Type.HILLS, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.MODIFIED_GRAVELLY_MOUNTAINS, Type.MOUNTAIN, Type.SPARSE, Type.RARE, Type.OVERWORLD, Type.MODIFIED);
        addTypes(Biomes.SHATTERED_SAVANNA, Type.HOT, Type.DRY, Type.SPARSE, Type.SAVANNA, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.SHATTERED_SAVANNA_PLATEAU, Type.HOT, Type.DRY, Type.SPARSE, Type.SAVANNA, Type.HILLS, Type.RARE, Type.OVERWORLD, Type.PLATEAU);
        addTypes(Biomes.ERODED_BADLANDS, Type.HOT, Type.DRY, Type.SPARSE, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD);
        addTypes(Biomes.MODIFIED_WOODED_BADLANDS_PLATEAU, Type.HOT, Type.DRY, Type.SPARSE, Type.HILLS, Type.RARE, Type.OVERWORLD, Type.PLATEAU, Type.MODIFIED);
        addTypes(Biomes.MODIFIED_BADLANDS_PLATEAU, Type.HOT, Type.DRY, Type.SPARSE, Type.MOUNTAIN, Type.RARE, Type.OVERWORLD, Type.PLATEAU, Type.MODIFIED);
        addTypes(Biomes.BAMBOO_JUNGLE, Type.HOT, Type.WET, Type.RARE, Type.JUNGLE, Type.OVERWORLD);
        addTypes(Biomes.BAMBOO_JUNGLE_HILLS, Type.HOT, Type.WET, Type.RARE, Type.JUNGLE, Type.HILLS, Type.OVERWORLD);
        addTypes(Biomes.SOUL_SAND_VALLEY, Type.HOT, Type.DRY, Type.NETHER);
        addTypes(Biomes.CRIMSON_FOREST, Type.HOT, Type.DRY, Type.NETHER, Type.FOREST);
        addTypes(Biomes.WARPED_FOREST, Type.HOT, Type.DRY, Type.NETHER, Type.FOREST);
        addTypes(Biomes.BASALT_DELTAS, Type.HOT, Type.DRY, Type.NETHER);
    }
}
