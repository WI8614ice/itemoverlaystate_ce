package com.queeng.ctcardmodelfix.predicate;

import com.google.gson.JsonElement;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class IosPredicateRegistry {

    public interface Predicate {
        boolean test(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json);
    }

    private static final Map<ResourceLocation, Predicate> PREDICATES = new LinkedHashMap<>();

    private IosPredicateRegistry() {
    }

    public static void register(ResourceLocation id, Predicate predicate) {
        PREDICATES.put(id, predicate);
    }

    public static void registerIos(String name, Predicate predicate) {
        register(new ResourceLocation("ios", name), predicate);
    }

    public static boolean isPredicate(ResourceLocation id) {
        return PREDICATES.containsKey(id);
    }

    public static boolean test(ResourceLocation modelRL, ResourceLocation id, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        Predicate predicate = PREDICATES.get(id);
        return predicate != null && predicate.test(modelRL, stack, world, entity, json);
    }
}
