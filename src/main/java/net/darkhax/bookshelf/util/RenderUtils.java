/**
 * This class was created by <Darkhax>. It is distributed as part of Bookshelf. You can find
 * the original source here: https://github.com/Darkhax-Minecraft/Bookshelf
 *
 * Bookshelf is Open Source and distributed under the GNU Lesser General Public License version
 * 2.1.
 */
package net.darkhax.bookshelf.util;

import java.util.BitSet;
import java.util.List;
import java.util.Random;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndBiomeGetter;
import net.minecraft.world.level.BlockLayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;

@Environment(EnvType.CLIENT)
public final class RenderUtils {
    
    private static final Random RANDOM = new Random();
    private static final BitSet BITS = new BitSet(3);
    
    /**
     * Gets the particle texture for an item stack.
     *
     * @param stack The item to get the particle texture of.
     * @return The particle texture for the item stack.
     */
    public static TextureAtlasSprite getParticleSprite (ItemStack stack) {
        
        return Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack).getParticleIcon();
    }
    
    /**
     * Gets the particle sprite for a block with world context.
     *
     * @param state The state to get the particle texture of.
     * @param world The world the block is in.
     * @param pos The position of the block.
     * @return The particle texture for the block state.
     */
    public TextureAtlasSprite getParticleSprite (BlockState state, Level world, BlockPos pos) {
        
        return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
    }
    
    /**
     * Gets the particle texture for a block state.
     *
     * @param state The state to get the particle texture of.
     * @return The particle texture for the block state.
     */
    public static TextureAtlasSprite getParticleSprite (BlockState state) {
        
        return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getParticleIcon(state);
    }
    
    /**
     * Gets a model by it's location name.
     *
     * @param name The model location name.
     * @return The associated model.
     */
    public static BakedModel getModel (ModelResourceLocation name) {
        
        return Minecraft.getInstance().getBlockRenderer().getBlockModelShaper().getModelManager().getModel(name);
    }
    
    /**
     * Gets a model for an item stack.
     *
     * @param stack The stack to get the model for.
     * @return The model for the stack.
     */
    public static BakedModel getModel (ItemStack stack) {
        
        return Minecraft.getInstance().getItemRenderer().getItemModelShaper().getItemModel(stack);
    }
    
    /**
     * Gets a model for a block state.
     *
     * @param state The state to get the model for.
     * @return The model for the state.
     */
    public static BakedModel getModel (BlockState state) {
        
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }
    
    /**
     * Renders a block model. Allows the sites rendered to be specifically controlled by the
     * caller.
     *
     * @param renderer The block model renderer instance.
     * @param world The world instance.
     * @param model The model to render.
     * @param state The state of the block.
     * @param pos The position of the block.
     * @param buffer The render buffer.
     * @param sides The sides of the model to render.
     */
    public static void renderModel (ModelBlockRenderer renderer, BlockAndBiomeGetter world, BakedModel model, BlockState state, BlockPos pos, BufferBuilder buffer, Direction[] sides) {
        
        // Renders only the sided model quads.
        for (final Direction side : sides) {
            
            RANDOM.setSeed(0L);
            final List<BakedQuad> sidedQuads = model.getQuads(state, side, RANDOM);
            
            if (!sidedQuads.isEmpty()) {
                
                final int lightForSide = state.getBlock().getLightColor(state, world, pos.relative(side));
                renderer.renderModelFaceFlat(world, state, pos, lightForSide, false, buffer, sidedQuads, BITS);
            }
        }
        
        // Renders the non-sided model quads.
        RANDOM.setSeed(0L);
        final List<BakedQuad> unsidedQuads = model.getQuads(state, null, RANDOM);
        
        if (!unsidedQuads.isEmpty()) {
            
            renderer.renderModelFaceFlat(world, state, pos, -1, true, buffer, unsidedQuads, BITS);
        }
    }
    
    /**
     * Finds the render layer of a block.
     *
     * @param state The block to get the layer of.
     * @return The render layer for the block.
     */
    public static BlockLayer findRenderType (BlockState state) {
        
        return state.getBlock().getRenderLayer();
    }
    
    /**
     * Renders a block state onto the screen as if it were in the world. The block is drawn right
     * away using the current GL matrix. The corner of the block will be at the origin.
     *
     * @param state The block state to render.
     * @param world The world context for rendering the state.
     * @param pos The position to render the block state at.
     * @param light Packed lighting data. This is only used by fluids.
     * @param withFluid Should fluid states be rendered?
     * @param preferredSides The sides of the block that should rendered. This is used to cull
     *        the sides that you don't want. Due to invasive changes made by Optifine this will
     *        be ignored when Optifine is installed.
     */
    public static void renderState (BlockState state, Level world, BlockPos pos, int light, boolean withFluid, Direction... preferredSides) {
        
        final BufferBuilder buffer = Tesselator.getInstance().getBuilder();
        final boolean translucent = findRenderType(state) == BlockLayer.TRANSLUCENT;
        
        Minecraft.getInstance().getTextureManager().bind(TextureAtlas.LOCATION_BLOCKS);
        Lighting.turnOff();
        GlStateManager.shadeModel(Minecraft.useAmbientOcclusion() ? 7425 : 7424);
        
        if (translucent) {
            
            enableBlend();
        }
        
        // The renderer will add the position to every vertex, so it needs to be removed.
        buffer.begin(7, DefaultVertexFormat.BLOCK);
        buffer.offset(-pos.getX(), -pos.getY(), -pos.getZ());
        
        if (!ModUtils.isOptifineLoaded()) {
            
            renderBlock(state, world, pos, buffer, preferredSides);
        }
        
        else {
            
            renderBlock(state, world, pos, buffer);
        }
        
        buffer.offset(0, 0, 0);
        Tesselator.getInstance().end();
        
        if (withFluid) {
            
            // Handle fluids and waterlogging.
            final FluidState fluidState = state.getFluidState();
            
            if (fluidState != null && !fluidState.isEmpty()) {
                
                final Fluid fluid = fluidState.getType();
                final FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
                
                if (handler != null) {
                    
                    // The color from Fabric has no transparency data.
                    final int[] color = unpackColor(handler.getFluidColor(world, pos, fluidState) | 0xff000000);
                    final TextureAtlasSprite sprite = handler.getFluidSprites(world, pos, fluidState)[0];
                    
                    enableBlend();
                    buffer.begin(7, DefaultVertexFormat.BLOCK);
                    renderBlockSprite(buffer, sprite, light, color);
                    Tesselator.getInstance().end();
                }
            }
        }
        
        GlStateManager.disableBlend();
        GlStateManager.shadeModel(7424);
        Lighting.turnOn();
    }
    
    private static void enableBlend () {
        
        GlStateManager.enableBlend();
        GlStateManager.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
    }
    
    /**
     * Renders a block state into the world.
     *
     * @param state The state to render.
     * @param world The world context to render into.
     * @param pos The position of the block.
     * @param buffer The render buffer.
     * @param renderSides The sides to render, allows faces to be culled.
     */
    private static void renderBlock (BlockState state, Level world, BlockPos pos, BufferBuilder buffer, Direction[] renderSides) {
        
        final BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        renderModel(dispatcher.getModelRenderer(), world, dispatcher.getBlockModel(state), state, pos, buffer, renderSides);
    }
    
    /**
     * Renders a block state into the world. This only exists for optifine compatibility mode.
     *
     * @param state The state to render.
     * @param world The world context to render into.
     * @param pos The position of the block.
     * @param buffer The render buffer.
     */
    private static void renderBlock (BlockState state, Level world, BlockPos pos, BufferBuilder buffer) {
        
        final BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        final BakedModel model = dispatcher.getBlockModel(state);
        final boolean useAO = Minecraft.useAmbientOcclusion() && state.getLightEmission() == 0 && model.useAmbientOcclusion();
        renderModel(dispatcher.getModelRenderer(), useAO, world, model, state, pos, buffer, false);
    }
    
    /**
     * This only exists for optifine compatibility mode.
     */
    private static boolean renderModel (ModelBlockRenderer renderer, boolean useAO, BlockAndBiomeGetter world, BakedModel model, BlockState state, BlockPos pos, BufferBuilder buffer, boolean checkSides) {
        
        try {
            
            return useAO ? renderer.tesselateWithAO(world, model, state, pos, buffer, checkSides, RANDOM, 0L) : renderer.tesselateWithoutAO(world, model, state, pos, buffer, checkSides, RANDOM, 0L);
        }
        
        catch (final Throwable throwable) {
            
            final CrashReport crashreport = CrashReport.forThrowable(throwable, "Tesselating block model");
            final CrashReportCategory crashreportcategory = crashreport.addCategory("Block model being tesselated");
            CrashReportCategory.populateBlockDetails(crashreportcategory, pos, state);
            crashreportcategory.setDetail("Using AO", useAO);
            throw new ReportedException(crashreport);
        }
    }
    
    public static void renderLinesWrapped (int x, int y, Component text, int textWidth) {
        
        final Font font = Minecraft.getInstance().font;
        renderLinesWrapped(font, x, y, font.lineHeight, 0, text, textWidth);
    }
    
    public static void renderLinesWrapped (Font fontRenderer, int x, int y, int spacing, int defaultColor, Component text, int textWidth) {
        
        // trimStringToWidth is actually wrapToWidth
        renderLinesWrapped(fontRenderer, x, y, spacing, defaultColor, fontRenderer.split(text.getColoredString(), textWidth));
    }
    
    public static void renderLinesWrapped (Font fontRenderer, int x, int y, int spacing, int defaultColor, List<String> lines) {
        
        for (int lineNum = 0; lineNum < lines.size(); lineNum++) {
            
            final String lineFragment = lines.get(lineNum);
            fontRenderer.draw(lineFragment, x, y + lineNum * spacing, defaultColor);
        }
    }
    
    public static int renderLinesReversed (int x, int y, Component text, int textWidth) {
        
        final Font font = Minecraft.getInstance().font;
        return renderLinesReversed(font, x, y, font.lineHeight, 0xffffff, text, textWidth);
    }
    
    public static int renderLinesReversed (Font fontRenderer, int x, int y, int spacing, int defaultColor, Component text, int textWidth) {
        
        // trimStringToWidth is actually wrapToWidth
        return renderLinesReversed(fontRenderer, x, y, spacing, defaultColor, fontRenderer.split(text.getColoredString(), textWidth));
    }
    
    public static int renderLinesReversed (Font fontRenderer, int x, int y, int spacing, int defaultColor, List<String> lines) {
        
        final int lineCount = lines.size();
        for (int lineNum = lineCount - 1; lineNum >= 0; lineNum--) {
            
            final String lineFragment = lines.get(lineCount - 1 - lineNum);
            fontRenderer.draw(lineFragment, x, y - (lineNum + 1) * (spacing + 1), defaultColor);
        }
        
        return lineCount * (spacing + 1);
    }
    
    /**
     * Unpacks a color into ARGB byte channels.
     *
     * @param color The color to unpack.
     * @return An array containing the ARGB color channels.
     */
    public static int[] unpackColor (int color) {
        
        final int[] colors = new int[4];
        colors[0] = color >> 24 & 0xff; // alpha
        colors[1] = color >> 16 & 0xff; // red
        colors[2] = color >> 8 & 0xff; // green
        colors[3] = color & 0xff; // blue
        return colors;
    }
    
    /**
     * Renders a block sprite as a cube.
     *
     * @param builder The vertex builder.
     * @param sprite The sprite to render.
     * @param light The packed lighting data.
     * @param color RGBA color to render.
     */
    public static void renderBlockSprite (BufferBuilder builder, TextureAtlasSprite sprite, int light, int[] color) {
        
        renderBlockSprite(builder, sprite, light, 0f, 1f, 0f, 1f, 0f, 1f, color);
    }
    
    /**
     * Renders a block sprite as a cube.
     *
     * @param builder The vertex builder.
     * @param sprite The sprite to render.
     * @param light The packed lighting data.
     * @param x1 The min x width of the cube to render. Between 0 and 1.
     * @param x2 The max x width of the cube to render. Between 0 and 1.
     * @param y1 The min y width of the cube to render. Between 0 and 1.
     * @param y2 The max y width of the cube to render. Between 0 and 1.
     * @param z1 The min z width of the cube to render. Between 0 and 1.
     * @param z2 The max z width of the cube to render. Between 0 and 1.
     * @param color RGBA color to render.
     */
    public static void renderBlockSprite (BufferBuilder builder, TextureAtlasSprite sprite, int light, float x1, float x2, float y1, float y2, float z1, float z2, int[] color) {
        
        renderSpriteSide(builder, sprite, Direction.DOWN, light, x1, x2, y1, y2, z1, z2, color);
        renderSpriteSide(builder, sprite, Direction.UP, light, x1, x2, y1, y2, z1, z2, color);
        renderSpriteSide(builder, sprite, Direction.NORTH, light, x1, x2, y1, y2, z1, z2, color);
        renderSpriteSide(builder, sprite, Direction.SOUTH, light, x1, x2, y1, y2, z1, z2, color);
        renderSpriteSide(builder, sprite, Direction.WEST, light, x1, x2, y1, y2, z1, z2, color);
        renderSpriteSide(builder, sprite, Direction.EAST, light, x1, x2, y1, y2, z1, z2, color);
    }
    
    /**
     * Renders a block sprite as a side of a cube.
     *
     * @param builder The vertex builder.
     * @param sprite The sprite to render.
     * @param side The side of the cube to render.
     * @param light The packed lighting data.
     * @param x1 The min x width of the cube to render. Between 0 and 1.
     * @param x2 The max x width of the cube to render. Between 0 and 1.
     * @param y1 The min y width of the cube to render. Between 0 and 1.
     * @param y2 The max y width of the cube to render. Between 0 and 1.
     * @param z1 The min z width of the cube to render. Between 0 and 1.
     * @param z2 The max z width of the cube to render. Between 0 and 1.
     * @param color RGBA color to render.
     */
    public static void renderSpriteSide (BufferBuilder builder, TextureAtlasSprite sprite, Direction side, int light, float x1, float x2, float y1, float y2, float z1, float z2, int[] color) {
        
        // Convert block size to pixel size
        final double px1 = x1 * 16;
        final double px2 = x2 * 16;
        final double py1 = y1 * 16;
        final double py2 = y2 * 16;
        final double pz1 = z1 * 16;
        final double pz2 = z2 * 16;
        
        if (side == Direction.DOWN) {
            final float u1 = sprite.getU(px1);
            final float u2 = sprite.getU(px2);
            final float v1 = sprite.getV(pz1);
            final float v2 = sprite.getV(pz2);
            builder.vertex(x1, y1, z2).color(color[1], color[2], color[3], color[0]).uv(u1, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y1, z1).color(color[1], color[2], color[3], color[0]).uv(u1, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y1, z1).color(color[1], color[2], color[3], color[0]).uv(u2, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y1, z2).color(color[1], color[2], color[3], color[0]).uv(u2, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
        }
        
        if (side == Direction.UP) {
            final float u1 = sprite.getU(px1);
            final float u2 = sprite.getU(px2);
            final float v1 = sprite.getV(pz1);
            final float v2 = sprite.getV(pz2);
            builder.vertex(x1, y2, z2).color(color[1], color[2], color[3], color[0]).uv(u1, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y2, z2).color(color[1], color[2], color[3], color[0]).uv(u2, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y2, z1).color(color[1], color[2], color[3], color[0]).uv(u2, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y2, z1).color(color[1], color[2], color[3], color[0]).uv(u1, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
        }
        
        if (side == Direction.NORTH) {
            final float u1 = sprite.getU(px1);
            final float u2 = sprite.getU(px2);
            final float v1 = sprite.getV(py1);
            final float v2 = sprite.getV(py2);
            builder.vertex(x1, y1, z1).color(color[1], color[2], color[3], color[0]).uv(u1, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y2, z1).color(color[1], color[2], color[3], color[0]).uv(u1, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y2, z1).color(color[1], color[2], color[3], color[0]).uv(u2, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y1, z1).color(color[1], color[2], color[3], color[0]).uv(u2, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
        }
        
        if (side == Direction.SOUTH) {
            final float u1 = sprite.getU(px1);
            final float u2 = sprite.getU(px2);
            final float v1 = sprite.getV(py1);
            final float v2 = sprite.getV(py2);
            builder.vertex(x2, y1, z2).color(color[1], color[2], color[3], color[0]).uv(u2, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y2, z2).color(color[1], color[2], color[3], color[0]).uv(u2, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y2, z2).color(color[1], color[2], color[3], color[0]).uv(u1, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y1, z2).color(color[1], color[2], color[3], color[0]).uv(u1, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
        }
        
        if (side == Direction.WEST) {
            final float u1 = sprite.getU(py1);
            final float u2 = sprite.getU(py2);
            final float v1 = sprite.getV(pz1);
            final float v2 = sprite.getV(pz2);
            builder.vertex(x1, y1, z2).color(color[1], color[2], color[3], color[0]).uv(u1, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y2, z2).color(color[1], color[2], color[3], color[0]).uv(u2, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y2, z1).color(color[1], color[2], color[3], color[0]).uv(u2, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x1, y1, z1).color(color[1], color[2], color[3], color[0]).uv(u1, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
        }
        
        if (side == Direction.EAST) {
            final float u1 = sprite.getU(py1);
            final float u2 = sprite.getU(py2);
            final float v1 = sprite.getV(pz1);
            final float v2 = sprite.getV(pz2);
            builder.vertex(x2, y1, z1).color(color[1], color[2], color[3], color[0]).uv(u1, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y2, z1).color(color[1], color[2], color[3], color[0]).uv(u2, v1).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y2, z2).color(color[1], color[2], color[3], color[0]).uv(u2, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
            builder.vertex(x2, y1, z2).color(color[1], color[2], color[3], color[0]).uv(u1, v2).uv2(light >> 16 & 0xffff, light & 0xffff).endVertex();
        }
    }
}
