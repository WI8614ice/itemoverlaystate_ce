package com.queeng.ctcardmodelfix;

import com.queeng.ctcardmodelfix.predicate.IosPredicateRegistry;
import com.queeng.ctcardmodelfix.predicate.checker.EnchantmentConditionChecker;
import com.queeng.ctcardmodelfix.predicate.checker.ItemStackConditionChecker;
import com.queeng.ctcardmodelfix.predicate.checker.NBTConditionChecker;
import com.queeng.ctcardmodelfix.predicate.checker.WorldConditionChecker;

public final class IosPredicates {

    private static boolean initialized;

    private IosPredicates() {
    }

    public static void initDefaults() {
        if (initialized) {
            return;
        }
        initialized = true;
        IosPredicateRegistry.registerIos("stacking", ItemStackConditionChecker::stacking);
        IosPredicateRegistry.registerIos("damage", ItemStackConditionChecker::damage);
        IosPredicateRegistry.registerIos("nbt", NBTConditionChecker::nbt);
        IosPredicateRegistry.registerIos("include_nbt", NBTConditionChecker::includeNbt);
        IosPredicateRegistry.registerIos("enchantment", EnchantmentConditionChecker::enchantment);
        IosPredicateRegistry.registerIos("include_enchantment", EnchantmentConditionChecker::includeEnchantment);
        IosPredicateRegistry.registerIos("name", ItemStackConditionChecker::name);
        IosPredicateRegistry.registerIos("day", WorldConditionChecker::day);
        IosPredicateRegistry.registerIos("time", WorldConditionChecker::time);
    }
}
