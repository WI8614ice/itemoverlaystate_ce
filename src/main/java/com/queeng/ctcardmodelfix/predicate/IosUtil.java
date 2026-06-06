package com.queeng.ctcardmodelfix.predicate;

import com.google.gson.JsonElement;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class IosUtil {

    private static final Pattern PERCENTAGE = Pattern.compile("^ *-?\\d+(\\.\\d+)?% *$");
    private static final Pattern EXTRACT_NUMBER = Pattern.compile(" *-?\\d+(\\.\\d+)? *");

    private IosUtil() {
    }

    public static boolean numericalJudgment(JsonElement element, int count) {
        return element.isJsonPrimitive() && element.getAsJsonPrimitive().isNumber() && count >= element.getAsJsonPrimitive().getAsInt();
    }

    public static boolean percentageJudgment(JsonElement element, float count, int maxCount) {
        if (!element.isJsonPrimitive() || !element.getAsJsonPrimitive().isString()) {
            return false;
        }
        String value = element.getAsString().toLowerCase().trim();
        if (!PERCENTAGE.matcher(value).matches()) {
            return false;
        }
        return count / maxCount >= getAFloat(value) / 100.0F;
    }

    public static float getAFloat(String value) {
        Matcher matcher = EXTRACT_NUMBER.matcher(value);
        return matcher.find() ? Float.parseFloat(matcher.group()) : 0.0F;
    }
}
