package com.queeng.ctcardmodelfix.predicate.checker;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagByte;
import net.minecraft.nbt.NBTTagByteArray;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.nbt.NBTTagEnd;
import net.minecraft.nbt.NBTTagFloat;
import net.minecraft.nbt.NBTTagInt;
import net.minecraft.nbt.NBTTagIntArray;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagLong;
import net.minecraft.nbt.NBTTagShort;
import net.minecraft.nbt.NBTTagString;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public final class NBTConditionChecker {

    private NBTConditionChecker() {
    }

    public static boolean nbt(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        if (!json.isJsonObject() && !json.isJsonArray()) {
            return false;
        }
        return areNBTEquals(stack.serializeNBT(), json);
    }

    public static boolean includeNbt(ResourceLocation modelRL, ItemStack stack, @Nullable World world, @Nullable EntityLivingBase entity, JsonElement json) {
        NBTTagCompound nbt = stack.serializeNBT();
        NBTTagCompound tag = nbt.getCompoundTag("tag");
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isString()) {
            String text = json.getAsString();
            return nbt.hasKey(text) || (nbt.hasKey("tag") && tag.hasKey(text));
        }
        if (!json.isJsonArray()) {
            return false;
        }
        for (JsonElement element : json.getAsJsonArray()) {
            if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
                continue;
            }
            String text = element.getAsString();
            if (!nbt.hasKey(text) && !(nbt.hasKey("tag") && tag.hasKey(text))) {
                return false;
            }
        }
        return true;
    }

    private static boolean areNBTEquals(NBTBase itemNbt, JsonElement json) {
        if (json.isJsonArray()) {
            JsonArray array = json.getAsJsonArray();
            for (JsonElement element : array) {
                if (!areNBTEquals(itemNbt, element)) {
                    return false;
                }
            }
            return true;
        }
        if (!(json.isJsonObject() && itemNbt instanceof NBTTagCompound)) {
            return false;
        }
        NBTTagCompound itemCompound = (NBTTagCompound) itemNbt;
        JsonObject object = json.getAsJsonObject();
        for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
            if (!itemCompound.hasKey(entry.getKey())) {
                return false;
            }
            NBTBase nbt = itemCompound.getTag(entry.getKey());
            JsonElement value = entry.getValue();
            switch (nbt.getId()) {
                case 0:
                    if (areNBTEqualsAEnd(nbt)) {
                        return false;
                    }
                    break;
                case 1:
                case 2:
                case 3:
                case 4:
                case 5:
                case 6:
                    if (areNBTEqualsANumber(value, nbt)) {
                        return false;
                    }
                    break;
                case 7:
                case 9:
                case 11:
                case 12:
                    if (areNBTEqualsAArray(value, nbt)) {
                        return false;
                    }
                    break;
                case 8:
                    if (areNBTEqualsAString(value, nbt)) {
                        return false;
                    }
                    break;
                case 10:
                    if (areNBTEqualsACompound(value, nbt)) {
                        return false;
                    }
                    break;
                default:
                    return false;
            }
        }
        return true;
    }

    private static boolean areNBTEqualsACompound(JsonElement value, NBTBase nbt) {
        return !value.isJsonObject() || !(nbt instanceof NBTTagCompound) || !areNBTEquals(nbt, value);
    }

    private static boolean areNBTEqualsAString(JsonElement value, NBTBase nbt) {
        return !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isString() || !(nbt instanceof NBTTagString) || !value.getAsString().equals(((NBTTagString) nbt).getString());
    }

    private static boolean areNBTEqualsAArray(JsonElement value, NBTBase nbt) {
        if (!value.isJsonArray()) {
            return true;
        }
        if (nbt instanceof NBTTagByteArray) {
            List<Byte> list = new ArrayList<>();
            for (byte b : ((NBTTagByteArray) nbt).getByteArray()) {
                list.add(b);
            }
            for (JsonElement element : value.getAsJsonArray()) {
                if (!list.contains(element.getAsByte())) {
                    return true;
                }
            }
            return false;
        }
        if (nbt instanceof NBTTagIntArray) {
            List<Integer> list = new ArrayList<>();
            for (int i : ((NBTTagIntArray) nbt).getIntArray()) {
                list.add(i);
            }
            for (JsonElement element : value.getAsJsonArray()) {
                if (!list.contains(element.getAsInt())) {
                    return true;
                }
            }
            return false;
        }
        if (nbt instanceof NBTTagList) {
            for (NBTBase tag : (NBTTagList) nbt) {
                if (!areNBTEquals(tag, value)) {
                    return true;
                }
            }
            return false;
        }
        if (nbt.getClass().getName().equals("net.minecraft.nbt.NBTTagLongArray")) {
            List<Long> list = new ArrayList<>();
            for (long l : extractLongArray(nbt)) {
                list.add(l);
            }
            for (JsonElement element : value.getAsJsonArray()) {
                if (!list.contains(element.getAsLong())) {
                    return true;
                }
            }
            return false;
        }
        return true;
    }

    private static long[] extractLongArray(NBTBase nbt) {
        try {
            Method method = nbt.getClass().getDeclaredMethod("getLongArray");
            method.setAccessible(true);
            return (long[]) method.invoke(nbt);
        } catch (Exception ignored) {
            return new long[0];
        }
    }

    private static boolean areNBTEqualsANumber(JsonElement value, NBTBase nbt) {
        if (!value.isJsonPrimitive()) {
            return true;
        }
        JsonPrimitive primitive = value.getAsJsonPrimitive();
        if (primitive.isBoolean()) {
            return !(nbt instanceof NBTTagByte) || ((((NBTTagByte) nbt).getByte() == 0) == primitive.getAsBoolean());
        }
        if (!primitive.isNumber()) {
            return true;
        }
        Number number = primitive.getAsNumber();
        if (nbt instanceof NBTTagByte) {
            return ((NBTTagByte) nbt).getByte() < number.byteValue();
        }
        if (nbt instanceof NBTTagShort) {
            return ((NBTTagShort) nbt).getShort() < number.shortValue();
        }
        if (nbt instanceof NBTTagInt) {
            return ((NBTTagInt) nbt).getInt() < number.intValue();
        }
        if (nbt instanceof NBTTagLong) {
            return ((NBTTagLong) nbt).getLong() < number.longValue();
        }
        if (nbt instanceof NBTTagFloat) {
            return ((NBTTagFloat) nbt).getFloat() < number.floatValue();
        }
        if (nbt instanceof NBTTagDouble) {
            return ((NBTTagDouble) nbt).getDouble() < number.doubleValue();
        }
        return true;
    }

    private static boolean areNBTEqualsAEnd(NBTBase nbt) {
        return !(nbt instanceof NBTTagEnd);
    }
}
