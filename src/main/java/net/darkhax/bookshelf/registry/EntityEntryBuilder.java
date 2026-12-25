/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.registry;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.EntityRegistry;

/**
 * Collects the information that is needed to register an entity. Forge added a builder with the
 * same name after Minecraft 1.12.1, so this one is used in this version.
 */
public class EntityEntryBuilder<E extends Entity> {

    private Class<? extends E> entity;

    private ResourceLocation id;

    private int networkId;

    private String name;

    private int trackingRange = 64;

    private int trackingUpdateFrequency = 1;

    private boolean trackingVelocityUpdates = true;

    private boolean hasEgg = false;

    private int primaryColor;

    private int secondaryColor;

    private EntityEntryBuilder () {

    }

    public static <E extends Entity> EntityEntryBuilder<E> create () {

        return new EntityEntryBuilder<>();
    }

    /**
     * Sets the class of the entity.
     */
    public EntityEntryBuilder<E> entity (Class<? extends E> entity) {

        this.entity = entity;
        return this;
    }

    /**
     * Sets the registry name, and the network id. The network id has to be unique in the mod.
     */
    public EntityEntryBuilder<E> id (ResourceLocation id, int networkId) {

        this.id = id;
        this.networkId = networkId;
        return this;
    }

    /**
     * Sets the name that is used to translate the name of the entity.
     */
    public EntityEntryBuilder<E> name (String name) {

        this.name = name;
        return this;
    }

    /**
     * Sets how the entity is sent to players.
     */
    public EntityEntryBuilder<E> tracker (int range, int updateFrequency, boolean sendVelocityUpdates) {

        this.trackingRange = range;
        this.trackingUpdateFrequency = updateFrequency;
        this.trackingVelocityUpdates = sendVelocityUpdates;
        return this;
    }

    /**
     * Gives the entity a spawn egg.
     */
    public EntityEntryBuilder<E> egg (int primaryColor, int secondaryColor) {

        this.hasEgg = true;
        this.primaryColor = primaryColor;
        this.secondaryColor = secondaryColor;
        return this;
    }

    /**
     * Registers the entity. This is called by {@link AutoRegistry}.
     *
     * @param modid The id of the mod that owns the entity.
     */
    void register (String modid) {

        final Object mod = Loader.instance().getIndexedModList().get(modid).getMod();
        EntityRegistry.registerModEntity(this.id, this.entity, this.name, this.networkId, mod, this.trackingRange, this.trackingUpdateFrequency, this.trackingVelocityUpdates);

        if (this.hasEgg) {

            EntityRegistry.registerEgg(this.id, this.primaryColor, this.secondaryColor);
        }
    }
}
