/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.block.tileentity;

import net.darkhax.bookshelf.util.WorldUtils;
import net.fabricmc.fabric.api.block.entity.BlockEntityClientSerializable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.LazyLoadedValue;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class TileEntityBasic extends BlockEntity implements BlockEntityClientSerializable {
    
    /**
     * Notify the neighbors, notify the clients, and render the block on the main thread.
     */
    private static final int UPDATE_FLAGS = 1 | 2 | 8;
    
    private final LazyLoadedValue<ChunkPos> chunkPos;
    
    public TileEntityBasic(BlockEntityType<?> tileEntityType) {
        
        super(tileEntityType);
        this.chunkPos = new LazyLoadedValue<>( () -> new ChunkPos(this.worldPosition));
    }
    
    @Override
    public void load (BlockState state, CompoundTag dataTag) {
        
        this.deserialize(dataTag);
        super.load(state, dataTag);
    }
    
    @Override
    public CompoundTag save (CompoundTag dataTag) {
        
        this.serialize(dataTag);
        return super.save(dataTag);
    }
    
    @Override
    public CompoundTag toClientTag (CompoundTag dataTag) {
        
        return this.save(dataTag);
    }
    
    @Override
    public void fromClientTag (CompoundTag dataTag) {
        
        this.deserialize(dataTag);
    }
    
    /**
     * Synchronizes the server state of the tile with all clients tracking it.
     *
     * @param renderUpdate Whether or not a render update should happen as well. Only use this
     *        if you need to change the block model.
     */
    public void sync (boolean renderUpdate) {
        
        if (renderUpdate) {
            
            this.setChanged();
            final BlockState state = this.getState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, UPDATE_FLAGS);
        }
        
        else if (this.level instanceof ServerLevel) {
            
            final Packet<?> packet = this.getUpdatePacket();
            WorldUtils.sendToTracking((ServerLevel) this.level, this.getChunkPos(), packet, false);
        }
    }
    
    /**
     * Checks if the tile entity has a valid position.
     *
     * @return Whether or not the tile entity has a valid position.
     */
    public boolean hasPosition () {
        
        return this.worldPosition != null && this.worldPosition != BlockPos.ZERO;
    }
    
    /**
     * Checks if the tile entity has initialized, and is in a loaded chunk.
     *
     * @return Whether or not the tile entity is initialized and in a loaded chunk.
     */
    public boolean isLoaded () {
        
        return this.hasLevel() && this.hasPosition() && this.getLevel().hasChunkAt(this.getBlockPos());
    }
    
    /**
     * Gets the block state of the tile entity. Can be null if the tile is not loaded.
     *
     * @return The block state of the tile.
     */
    public BlockState getState () {
        
        return this.isLoaded() ? this.getLevel().getBlockState(this.worldPosition) : null;
    }
    
    /**
     * Gets the current chunk position of the tile. This is used to optimize chunk related
     * calculations. The chunk position is not serialized with the tile entity and is
     * initialized on demand.
     *
     * @return The ChunkPos that this tile entity is within.
     */
    public ChunkPos getChunkPos () {
        
        return this.chunkPos.get();
    }
    
    /**
     * Handles the ability to write custom NBT values to a BlockEntity.
     *
     * @param dataTag: The NBTTagCompound for the BlockEntity.
     */
    public abstract void serialize (CompoundTag dataTag);
    
    /**
     * Handles the ability to read custom NBT values from the BlockEntity's NBTTagCompound.
     *
     * @param dataTag: The NBTTagCompound for the BlockEntity.
     */
    public abstract void deserialize (CompoundTag dataTag);
}
