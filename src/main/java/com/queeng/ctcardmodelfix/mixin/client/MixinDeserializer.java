package com.queeng.ctcardmodelfix.mixin.client;

import com.google.common.collect.Maps;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.queeng.ctcardmodelfix.predicate.IosPredicateRegistry;
import com.queeng.ctcardmodelfix.mixinimod.client.IModItemOverride;
import java.lang.reflect.Type;
import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.util.JsonUtils;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(targets = "net.minecraft.client.renderer.block.model.ItemOverride$Deserializer")
public abstract class MixinDeserializer implements JsonDeserializer<ItemOverride> {

    @Shadow
    protected abstract Map<ResourceLocation, Float> makeMapResourceValues(JsonObject object);

    @Redirect(method = "makeMapResourceValues", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/JsonUtils;getFloat(Lcom/google/gson/JsonElement;Ljava/lang/String;)F"))
    private float ios$redirectGetFloat(JsonElement jsonElement, String key) {
        return IosPredicateRegistry.isPredicate(new ResourceLocation(key)) ? Float.MIN_VALUE : JsonUtils.getFloat(jsonElement, key);
    }

    @Inject(at = @At("HEAD"), method = "deserialize*", cancellable = true)
    private void ios$deserialize(JsonElement element, Type type, JsonDeserializationContext context, CallbackInfoReturnable<ItemOverride> cir) {
        JsonObject jsonObject = element.getAsJsonObject();
        Map<ResourceLocation, JsonElement> stringMap = Maps.newLinkedHashMap();
        JsonObject predicateObject = JsonUtils.getJsonObject(jsonObject, "predicate");
        for (Map.Entry<String, JsonElement> entry : predicateObject.entrySet()) {
            stringMap.put(new ResourceLocation(entry.getKey()), entry.getValue());
        }
        Map<ResourceLocation, Float> floatMap = makeMapResourceValues(jsonObject);
        ResourceLocation location = new ResourceLocation(JsonUtils.getString(jsonObject, "model"));
        IModItemOverride itemOverride = IModItemOverride.of(new ItemOverride(location, floatMap));
        itemOverride.ios$setMapResourceValues(stringMap);
        cir.setReturnValue((ItemOverride) itemOverride);
    }
}
