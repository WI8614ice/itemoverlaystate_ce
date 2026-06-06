package com.queeng.ctcardmodelfix.predicate.checker;

import com.google.gson.JsonElement;
import com.queeng.ctcardmodelfix.predicate.IosUtil;
import java.util.regex.Pattern;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class ItemStackConditionChecker {

    private ItemStackConditionChecker() {
    }

    public static boolean name(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        return json.isJsonPrimitive() && json.getAsJsonPrimitive().isString() && Pattern.compile(json.getAsString()).matcher(stack.getDisplayName()).matches();
    }

    public static boolean damage(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        if (!json.isJsonPrimitive()) {
            return false;
        }
        int damage = stack.getItemDamage();
        return IosUtil.numericalJudgment(json, damage) || IosUtil.percentageJudgment(json, damage, stack.getMaxDamage());
    }

    public static boolean stacking(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        if (!json.isJsonPrimitive()) {
            return false;
        }
        int count = stack.getCount();
        return IosUtil.numericalJudgment(json, count) || IosUtil.percentageJudgment(json, count, stack.getMaxStackSize());
    }
}
