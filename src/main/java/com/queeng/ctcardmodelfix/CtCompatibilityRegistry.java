package com.queeng.ctcardmodelfix;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.io.FileReader;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.util.ResourceLocation;

public final class CtCompatibilityRegistry {

    public static final class CtCompatibilityDefinition {

        public final String itemId;
        public final String defaultState;
        public final Map<String, ResourceLocation> stateModels;
        public final List<ResourceLocation> sprites;

        private CtCompatibilityDefinition(String itemId, String defaultState, Map<String, ResourceLocation> stateModels, List<ResourceLocation> sprites) {
            this.itemId = itemId;
            this.defaultState = defaultState;
            this.stateModels = stateModels;
            this.sprites = sprites;
        }
    }

    private static List<CtCompatibilityDefinition> definitions = new ArrayList<>();

    private CtCompatibilityRegistry() {
    }

    public static void load(File minecraftDir) {
        File modelsDir = new File(minecraftDir, "resources/contenttweaker/models/item");
        List<CtCompatibilityDefinition> scanned = scanContentTweakerModels(modelsDir);
        definitions = scanned;
        IosLogger.LOGGER.info("[Item Overlay State CE] CT compatibility auto-detected {} model definitions", definitions.size());
    }

    public static List<CtCompatibilityDefinition> definitions() {
        return definitions;
    }

    public static List<ResourceLocation> sprites() {
        List<ResourceLocation> sprites = new ArrayList<>();
        for (CtCompatibilityDefinition definition : definitions) {
            sprites.addAll(definition.sprites);
        }
        return sprites;
    }

    private static List<CtCompatibilityDefinition> scanContentTweakerModels(File modelsDir) {
        List<CtCompatibilityDefinition> result = new ArrayList<>();
        if (!modelsDir.isDirectory()) {
            return result;
        }

        File[] files = modelsDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) {
            return result;
        }

        for (File file : files) {
            if (file.getName().endsWith("_off.json") || file.getName().endsWith("_set.json") || file.getName().endsWith("_link.json")
                || file.getName().endsWith("_maintain.json") || file.getName().endsWith("_reprogress.json") || file.getName().endsWith("_empty.json")) {
                continue;
            }
            CtCompatibilityDefinition definition = parseRootModel(modelsDir, file);
            if (definition != null) {
                result.add(definition);
            }
        }

        return result;
    }

    private static CtCompatibilityDefinition parseRootModel(File modelsDir, File file) {
        try (FileReader reader = new FileReader(file)) {
            JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
            if (!root.has("overrides") || !root.get("overrides").isJsonArray()) {
                return null;
            }

            String fileName = file.getName();
            String itemName = fileName.substring(0, fileName.length() - 5);
            String itemId = "contenttweaker:" + itemName;

            Map<String, ResourceLocation> stateModels = new LinkedHashMap<>();
            List<ResourceLocation> sprites = new ArrayList<>();
            String defaultState = null;

            for (JsonElement overrideElement : root.getAsJsonArray("overrides")) {
                if (!overrideElement.isJsonObject()) {
                    continue;
                }
                JsonObject overrideObject = overrideElement.getAsJsonObject();
                if (!overrideObject.has("predicate") || !overrideObject.get("predicate").isJsonObject()) {
                    continue;
                }
                JsonObject predicate = overrideObject.getAsJsonObject("predicate");
                if (!predicate.has("ios:nbt") || !predicate.get("ios:nbt").isJsonObject()) {
                    continue;
                }
                JsonObject nbtObject = predicate.getAsJsonObject("ios:nbt");
                if (!nbtObject.has("ModelState")) {
                    continue;
                }
                String state = nbtObject.get("ModelState").getAsString();
                if (!overrideObject.has("model")) {
                    continue;
                }
                String modelPath = overrideObject.get("model").getAsString();
                File childModelFile = resolveChildModelFile(modelsDir, modelPath);
                ResourceLocation modelLocation = childModelFile != null ? toModelLocation(modelsDir, childModelFile) : new ResourceLocation(modelPath);
                stateModels.put(state, modelLocation);

                JsonObject childModel = readChildModel(childModelFile);
                if (childModel != null && childModel.has("textures") && childModel.get("textures").isJsonObject()) {
                    JsonObject textures = childModel.getAsJsonObject("textures");
                    if (textures.has("layer0")) {
                        sprites.add(new ResourceLocation(textures.get("layer0").getAsString()));
                    }
                }

                if (childModelFile == null) {
                    IosLogger.LOGGER.warn("[Item Overlay State CE] CT child model not found for {} state {} -> {}", itemId, state, modelPath);
                }

                if ("off".equals(state) && defaultState == null) {
                    defaultState = state;
                }
            }

            if (stateModels.isEmpty()) {
                return null;
            }
            if (defaultState == null) {
                defaultState = stateModels.keySet().iterator().next();
            }

            IosLogger.LOGGER.info(
                "[Item Overlay State CE] CT definition {} states={} default={}",
                itemId,
                stateModels,
                defaultState
            );

            return new CtCompatibilityDefinition(itemId, defaultState, stateModels, sprites);
        } catch (Exception e) {
            IosLogger.LOGGER.warn("[Item Overlay State CE] failed to parse CT model {}: {}", file.getName(), e.toString());
            return null;
        }
    }

    private static JsonObject readChildModel(File childFile) {
        if (childFile == null || !childFile.isFile()) {
            return null;
        }
        try {
            try (FileReader reader = new FileReader(childFile)) {
                return new JsonParser().parse(reader).getAsJsonObject();
            }
        } catch (Exception ignored) {
            return null;
        }
    }

    private static File resolveChildModelFile(File modelsDir, String modelPath) {
        String normalizedPath = normalizeModelPath(modelPath);
        File direct = new File(modelsDir, normalizedPath.replace('/', File.separatorChar) + ".json");
        if (direct.isFile()) {
            return direct;
        }

        String fileName = normalizedPath;
        int slashIndex = fileName.lastIndexOf('/');
        if (slashIndex >= 0) {
            fileName = fileName.substring(slashIndex + 1);
        }
        return findFileRecursively(modelsDir, fileName + ".json");
    }

    private static String normalizeModelPath(String modelPath) {
        String path = modelPath;
        if (path.startsWith("contenttweaker:item/")) {
            return path.substring("contenttweaker:item/".length());
        }
        if (path.startsWith("contenttweaker:")) {
            return path.substring("contenttweaker:".length());
        }
        return path;
    }

    private static File findFileRecursively(File dir, String fileName) {
        File[] files = dir.listFiles();
        if (files == null) {
            return null;
        }

        for (File file : files) {
            if (file.isDirectory()) {
                File nested = findFileRecursively(file, fileName);
                if (nested != null) {
                    return nested;
                }
            } else if (fileName.equals(file.getName())) {
                return file;
            }
        }

        return null;
    }

    private static ResourceLocation toModelLocation(File modelsDir, File childFile) {
        Path rootPath = modelsDir.toPath();
        Path childPath = childFile.toPath();
        String relative = rootPath.relativize(childPath).toString().replace(File.separatorChar, '/');
        if (relative.endsWith(".json")) {
            relative = relative.substring(0, relative.length() - 5);
        }
        return new ResourceLocation("contenttweaker", "item/" + relative);
    }
}
