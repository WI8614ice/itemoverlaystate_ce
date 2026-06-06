package com.queeng.ctcardmodelfix.mixinimod.client;

import com.google.gson.JsonElement;
import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.util.ResourceLocation;

public interface IModItemOverride {

    static IModItemOverride of(ItemOverride override) {
        return (IModItemOverride) override;
    }

    Map<ResourceLocation, JsonElement> ios$getMapResourceValues();

    void ios$setMapResourceValues(Map<ResourceLocation, JsonElement> values);
}
