package com.queeng.ctcardmodelfix;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.IBakedModel;
import net.minecraft.client.renderer.block.model.ItemOverrideList;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.event.ModelBakeEvent;
import net.minecraftforge.client.event.TextureStitchEvent;
import net.minecraftforge.client.model.IModel;
import net.minecraftforge.client.model.ModelLoaderRegistry;
import net.minecraftforge.common.model.TRSRTransformation;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class CtCompatibilityModelHandler {

    @SubscribeEvent
    public void onTextureStitch(TextureStitchEvent.Pre event) {
        TextureMap map = event.getMap();
        List<ResourceLocation> sprites = CtCompatibilityRegistry.sprites();
        for (ResourceLocation sprite : sprites) {
            map.registerSprite(sprite);
        }
        IosLogger.LOGGER.info("[Item Overlay State CE] registered {} CT compatibility sprites", sprites.size());
    }

    @SubscribeEvent
    public void onModelBake(ModelBakeEvent event) {
        for (CtCompatibilityRegistry.CtCompatibilityDefinition definition : CtCompatibilityRegistry.definitions()) {
            ModelResourceLocation inventoryLocation = new ModelResourceLocation(definition.itemId, "inventory");
            IBakedModel originalModel = event.getModelRegistry().getObject(inventoryLocation);
            if (originalModel == null) {
                continue;
            }

            Map<String, IBakedModel> resolvedModels = new java.util.LinkedHashMap<>();
            for (Map.Entry<String, ResourceLocation> entry : definition.stateModels.entrySet()) {
                IBakedModel baked = bakeModel(entry.getValue());
                if (baked != null) {
                    resolvedModels.put(entry.getKey(), baked);
                }
            }

            IBakedModel fallbackModel = resolvedModels.get(definition.defaultState);
            if (fallbackModel == null) {
                continue;
            }

            event.getModelRegistry().putObject(
                inventoryLocation,
                new DelegatingCtModel(originalModel, resolvedModels, fallbackModel, definition.defaultState)
            );
        }
    }

    private static IBakedModel bakeModel(ResourceLocation modelLocation) {
        try {
            IModel model = ModelLoaderRegistry.getModel(modelLocation);
            Function<ResourceLocation, TextureAtlasSprite> textureGetter =
                location -> Minecraft.getMinecraft().getTextureMapBlocks().getAtlasSprite(location.toString());
            return model.bake(TRSRTransformation.identity(), DefaultVertexFormats.ITEM, textureGetter);
        } catch (Exception e) {
            IosLogger.LOGGER.warn("[Item Overlay State CE] CT compatibility failed to bake model {}: {}", modelLocation, e.toString());
            return null;
        }
    }

    private static final class DelegatingCtModel implements IBakedModel {

        private final IBakedModel rootModel;
        private final Map<String, IBakedModel> stateModels;
        private final IBakedModel fallbackModel;
        private final String defaultState;
        private final ItemOverrideList overrides;

        private DelegatingCtModel(IBakedModel rootModel, Map<String, IBakedModel> stateModels, IBakedModel fallbackModel, String defaultState) {
            this.rootModel = rootModel;
            this.stateModels = stateModels;
            this.fallbackModel = fallbackModel;
            this.defaultState = defaultState;
            this.overrides = new CtCompatibilityOverrideList(this);
        }

        private IBakedModel resolve(ItemStack stack) {
            String state = this.defaultState;
            if (!stack.isEmpty()) {
                NBTTagCompound tag = stack.getTagCompound();
                if (tag != null && tag.hasKey("ModelState", 8)) {
                    state = tag.getString("ModelState");
                }
            }
            IBakedModel resolved = this.stateModels.get(state);
            return resolved != null ? resolved : this.fallbackModel;
        }

        @Override
        public List<BakedQuad> getQuads(IBlockState state, EnumFacing side, long rand) {
            return this.rootModel.getQuads(state, side, rand);
        }

        @Override
        public boolean isAmbientOcclusion() {
            return this.rootModel.isAmbientOcclusion();
        }

        @Override
        public boolean isGui3d() {
            return this.rootModel.isGui3d();
        }

        @Override
        public boolean isBuiltInRenderer() {
            return this.rootModel.isBuiltInRenderer();
        }

        @Override
        public TextureAtlasSprite getParticleTexture() {
            return this.fallbackModel.getParticleTexture();
        }

        @Override
        public net.minecraft.client.renderer.block.model.ItemCameraTransforms getItemCameraTransforms() {
            return this.rootModel.getItemCameraTransforms();
        }

        @Override
        public ItemOverrideList getOverrides() {
            return this.overrides;
        }
    }

    private static final class CtCompatibilityOverrideList extends ItemOverrideList {

        private final DelegatingCtModel owner;

        private CtCompatibilityOverrideList(DelegatingCtModel owner) {
            super(java.util.Collections.emptyList());
            this.owner = owner;
        }

        @Override
        public IBakedModel handleItemState(IBakedModel originalModel, ItemStack stack, World world, EntityLivingBase entity) {
            return this.owner.resolve(stack);
        }
    }

}
