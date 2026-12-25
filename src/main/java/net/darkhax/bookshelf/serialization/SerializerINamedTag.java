package net.darkhax.bookshelf.serialization;

import java.util.function.Function;

import com.google.gson.JsonElement;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.Tag;

public class SerializerINamedTag<T> implements ISerializer<Tag<T>> {
    
    private final Function<ResourceLocation, Tag<T>> builder;
    
    public SerializerINamedTag(Function<ResourceLocation, Tag<T>> builder) {
        
        this.builder = builder;
    }
    
    @Override
    public Tag<T> read (JsonElement json) {
        
        final ResourceLocation id = Serializers.RESOURCE_LOCATION.read(json);
        return this.builder.apply(id);
    }
    
    @Override
    public JsonElement write (Tag<T> toWrite) {
        
        return Serializers.RESOURCE_LOCATION.write(toWrite.getId());
    }
    
    @Override
    public Tag<T> read (FriendlyByteBuf buffer) {
        
        final ResourceLocation id = Serializers.RESOURCE_LOCATION.read(buffer);
        return this.builder.apply(id);
    }
    
    @Override
    public void write (FriendlyByteBuf buffer, Tag<T> toWrite) {
        
        Serializers.RESOURCE_LOCATION.write(buffer, toWrite.getId());
    }
}
