package net.darkhax.bookshelf.serialization;

import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;

import net.minecraft.core.Registry;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

public final class SerializerGameRegistry<V> implements ISerializer<V> {
    
    private final Registry<V> registry;
    
    public SerializerGameRegistry(Registry<V> registry) {
        
        this.registry = registry;
    }
    
    @Override
    public V read (JsonElement json) {
        
        final ResourceLocation id = Serializers.RESOURCE_LOCATION.read(json);
        return this.getFromId(id);
    }
    
    @Override
    public JsonElement write (V toWrite) {
        
        return Serializers.RESOURCE_LOCATION.write(this.registry.getKey(toWrite));
    }
    
    @Override
    public V read (FriendlyByteBuf buffer) {
        
        final ResourceLocation id = buffer.readResourceLocation();
        return this.getFromId(id);
    }
    
    @Override
    public void write (FriendlyByteBuf buffer, V toWrite) {
        
        buffer.writeResourceLocation(this.registry.getKey(toWrite));
    }
    
    @Override
    public Tag writeNBT (V toWrite) {
        
        return Serializers.RESOURCE_LOCATION.writeNBT(this.registry.getKey(toWrite));
    }
    
    @Override
    public V read (Tag nbt) {
        
        final ResourceLocation id = Serializers.RESOURCE_LOCATION.read(nbt);
        return this.getFromId(id);
    }
    
    private final V getFromId (ResourceLocation id) {
        
        return this.registry.getOptional(id).orElseThrow( () -> new JsonParseException("Could not find " + this.getRegistryName() + " with ID " + id.toString()));
    }
    
    @SuppressWarnings("unchecked")
    private String getRegistryName () {
        
        return String.valueOf(((Registry<Registry<V>>) (Registry<?>) Registry.REGISTRY).getKey(this.registry));
    }
}
