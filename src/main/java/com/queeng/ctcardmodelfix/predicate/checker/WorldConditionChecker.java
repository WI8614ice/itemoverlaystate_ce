package com.queeng.ctcardmodelfix.predicate.checker;

import com.google.gson.JsonElement;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class WorldConditionChecker {

    private WorldConditionChecker() {
    }

    public static boolean time(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        return world != null && json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber() && world.getWorldTime() >= json.getAsLong();
    }

    public static boolean day(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        if (world == null || !json.isJsonPrimitive() || !json.getAsJsonPrimitive().isNumber()) {
            return false;
        }
        long day = (world.getWorldInfo().getWorldTotalTime() / 24000L) + 1L;
        return day >= json.getAsLong();
    }
}
