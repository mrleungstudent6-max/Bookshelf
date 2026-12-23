package net.darkhax.bookshelf.common.impl.registry.adapter;

import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.world.level.block.Block;

import java.util.function.BiConsumer;

public record BlockRenderTypeAdapter(BiConsumer<Block, ChunkSectionLayer> bindFunc) {

    public void add(Block block, ChunkSectionLayer layer) {
        this.bindFunc.accept(block, layer);
    }
}