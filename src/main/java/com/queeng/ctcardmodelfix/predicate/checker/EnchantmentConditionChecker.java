package com.queeng.ctcardmodelfix.predicate.checker;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class EnchantmentConditionChecker {

    private EnchantmentConditionChecker() {
    }

    public static boolean enchantment(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        if (!json.isJsonObject()) {
            return false;
        }
        JsonObject object = json.getAsJsonObject();
        Map<ResourceLocation, Short> enchantments = getEnchantmentMap(stack);
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            ResourceLocation id = new ResourceLocation(entry.getKey());
            if (!enchantments.containsKey(id) || enchantments.get(id) < entry.getValue().getAsShort()) {
                return false;
            }
        }
        return true;
    }

    public static boolean includeEnchantment(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        Map<ResourceLocation, Short> enchantments = getEnchantmentMap(stack);
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            return enchantments.containsKey(new ResourceLocation(json.getAsString()));
        }
        if (!json.isJsonArray()) {
            return false;
        }
        for (JsonElement element : json.getAsJsonArray()) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                continue;
            }
            if (!enchantments.containsKey(new ResourceLocation(element.getAsString()))) {
                return false;
            }
        }
        return true;
    }

    private static Map<ResourceLocation, Short> getEnchantmentMap(ItemStack stack) {
        NBTTagList list = stack.getEnchantmentTagList();
        List<NBTTagCompound> compounds = new ArrayList<>();
        for (NBTBase base : list) {
            compounds.add((NBTTagCompound) base);
        }
        Map<ResourceLocation, Short> result = new HashMap<>();
        for (NBTTagCompound compound : compounds) {
            Enchantment enchantment = Enchantment.getEnchantmentByID(compound.getShort("id"));
            if (enchantment == null || enchantment.getRegistryName() == null) {
                continue;
            }
            result.put(enchantment.getRegistryName(), compound.getShort("lvl"));
        }
        return result;
    }
}
