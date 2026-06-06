package com.queeng.ctcardmodelfix.mixin.client;

import com.google.gson.JsonElement;
import com.queeng.ctcardmodelfix.predicate.IosPredicateRegistry;
import com.queeng.ctcardmodelfix.mixinimod.client.IModItemOverride;
import java.util.Map;
import net.minecraft.client.renderer.block.model.ItemOverride;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.IItemPropertyGetter;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@SideOnly(Side.CLIENT)
@Mixin(ItemOverride.class)
public abstract class MixinItemOverride implements IModItemOverride {

    @Shadow
    public abstract ResourceLocation getLocation();

    @Unique
    private Map<ResourceLocation, JsonElement> ios$mapResourceValues;

    @Override
    public Map<ResourceLocation, JsonElement> ios$getMapResourceValues() {
        return this.ios$mapResourceValues;
    }

    @Override
    public void ios$setMapResourceValues(Map<ResourceLocation, JsonElement> values) {
        this.ios$mapResourceValues = values;
    }

    @Inject(at = @At("HEAD"), method = "matchesItemStack", cancellable = true)
    private void ios$matchesItemStack(ItemStack stack, World world, EntityLivingBase entity, CallbackInfoReturnable<Boolean> cir) {
        if (this.ios$mapResourceValues == null || this.ios$mapResourceValues.isEmpty()) {
            return;
        }

        Item item = stack.getItem();
        for (Map.Entry<ResourceLocation, JsonElement> entry : this.ios$mapResourceValues.entrySet()) {
            ResourceLocation key = entry.getKey();
            JsonElement value = entry.getValue();

            if (IosPredicateRegistry.isPredicate(key)) {
                if (!IosPredicateRegistry.test(getLocation(), key, stack, world, entity, value)) {
                    cir.setReturnValue(false);
                    return;
                }
                continue;
            }

            if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
                continue;
            }

            IItemPropertyGetter getter = item.getPropertyGetter(key);
            if (getter == null || getter.apply(stack, world, entity) < value.getAsFloat()) {
                cir.setReturnValue(false);
                return;
            }
        }

        cir.setReturnValue(true);
    }
}
