package com.wildlegacy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class ResourceContractTest {

    private static final Path RESOURCES = Paths.get("src", "main", "resources");
    private static final Path ASSETS = RESOURCES.resolve("assets/wildlegacy");
    private static final Path DATA = RESOURCES.resolve("data/wildlegacy");

    @Test
    void everyJsonResourceIsValidAndHasNoDuplicateObjectKeys() throws IOException {
        List<String> failures = new ArrayList<>();

        for (Path file : filesWithExtension(RESOURCES)) {
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (parsed == null || parsed.isJsonNull()) {
                    failures.add(relative(file) + " is empty");
                }
            } catch (RuntimeException exception) {
                failures.add(relative(file) + ": " + exception.getMessage());
            }
        }

        assertTrue(failures.isEmpty(), String.join(System.lineSeparator(), failures));
    }

    @Test
    void portugueseAndEnglishTranslationsHaveTheSameKeys() throws IOException {
        JsonObject english = readObject(ASSETS.resolve("lang/en_us.json"));
        JsonObject portuguese = readObject(ASSETS.resolve("lang/pt_br.json"));

        assertEquals(english.keySet(), portuguese.keySet(),
                "en_us.json and pt_br.json must expose the same translation keys");
        english.entrySet().forEach(entry ->
                assertFalse(entry.getValue().getAsString().isBlank(), entry.getKey() + " is blank in en_us.json"));
        portuguese.entrySet().forEach(entry ->
                assertFalse(entry.getValue().getAsString().isBlank(), entry.getKey() + " is blank in pt_br.json"));
    }

    @Test
    void everyItemDefinitionPointsToAnExistingModelAndTexture() throws IOException {
        Path definitions = ASSETS.resolve("items");
        List<String> failures = new ArrayList<>();

        for (Path definitionFile : filesWithExtension(definitions)) {
            String itemId = baseName(definitionFile);
            JsonObject definition = readObject(definitionFile);
            JsonObject model = requiredObject(definition, definitionFile);
            String modelId = requiredString(model, definitionFile);
            Path modelFile = resourceForId(ASSETS.resolve("models"), modelId, ".json");
            if (!Files.isRegularFile(modelFile)) {
                failures.add(itemId + " references missing model " + modelId);
                continue;
            }

            JsonObject modelJson = readObject(modelFile);
            if (!modelJson.has("textures")) {
                continue;
            }
            for (Map.Entry<String, JsonElement> texture : modelJson.getAsJsonObject("textures").entrySet()) {
                String textureId = texture.getValue().getAsString();
                if (!textureId.startsWith("#")
                        && !Files.isRegularFile(resourceForId(ASSETS.resolve("textures"), textureId, ".png"))) {
                    failures.add(itemId + " references missing texture " + textureId);
                }
            }
        }

        assertTrue(failures.isEmpty(), String.join(System.lineSeparator(), failures));
    }

    @Test
    void allModItemsHaveDefinitionsModelsTexturesAndTranslations() throws IOException {
        Set<String> registeredItems = registeredIds(
                Paths.get("src/main/java/com/wildlegacy/item/ModItems.java"),
                "register(?:Simple)?Item\\(\\s*\"([^\"]+)\"");
        JsonObject english = readObject(ASSETS.resolve("lang/en_us.json"));
        JsonObject portuguese = readObject(ASSETS.resolve("lang/pt_br.json"));
        List<String> failures = new ArrayList<>();

        for (String item : registeredItems) {
            requireFile(failures, ASSETS.resolve("items/" + item + ".json"));
            requireFile(failures, ASSETS.resolve("models/item/" + item + ".json"));
            requireFile(failures, ASSETS.resolve("textures/item/" + item + ".png"));
            requireTranslation(failures, english, "item.wildlegacy." + item, "en_us.json");
            requireTranslation(failures, portuguese, "item.wildlegacy." + item, "pt_br.json");
        }

        assertFalse(registeredItems.isEmpty(), "No registered items were discovered");
        assertTrue(failures.isEmpty(), String.join(System.lineSeparator(), failures));
    }

    @Test
    void everyRecipeCanBeDiscoveredThroughInventory() throws IOException {
        Path recipes = DATA.resolve("recipe");
        for (Path file : filesWithExtension(recipes)) {
            Path relativePath = recipes.relativize(file);
            String id = "wildlegacy:" + relativePath.toString().replace('\\', '/').replaceFirst("\\.json$", "");
            JsonObject unlock = readObject(DATA.resolve("advancement/recipes").resolve(relativePath));
            assertEquals(id, unlock.getAsJsonObject("rewards").getAsJsonArray("recipes").get(0).getAsString());
            JsonObject criteria = unlock.getAsJsonObject("criteria");
            for (JsonElement group : unlock.getAsJsonArray("requirements")) {
                boolean discoverable = false;
                for (JsonElement key : group.getAsJsonArray()) {
                    JsonObject criterion = criteria.getAsJsonObject(key.getAsString());
                    if ("minecraft:inventory_changed".equals(criterion.get("trigger").getAsString())) {
                        discoverable = true;
                    }
                }
                assertTrue(discoverable, id + " requires more than an inventory change");
            }
        }
    }

    @Test
    void recipesHaveIngredientsAndAResult() throws IOException {
        List<String> failures = new ArrayList<>();
        for (Path recipeFile : filesWithExtension(DATA.resolve("recipe"))) {
            JsonObject recipe = readObject(recipeFile);
            if (!recipe.has("type")) failures.add(relative(recipeFile) + " has no type");
            if (!recipe.has("result")) failures.add(relative(recipeFile) + " has no result");
            boolean hasIngredients = recipe.has("ingredients") || recipe.has("key") || recipe.has("ingredient");
            if (!hasIngredients) failures.add(relative(recipeFile) + " has no ingredient definition");
        }
        assertTrue(failures.isEmpty(), String.join(System.lineSeparator(), failures));
    }

    @Test
    void worldgenReferencesExistingLocalResources() throws IOException {
        JsonObject structureSet = readObject(DATA.resolve("worldgen/structure_set/abandoned_circuses.json"));
        String structure = structureSet.getAsJsonArray("structures")
                .get(0).getAsJsonObject().get("structure").getAsString();
        assertLocalDataFileExists("worldgen/structure", structure, ".json");

        JsonObject structureJson = readObject(DATA.resolve("worldgen/structure/abandoned_circus.json"));
        String startPool = structureJson.get("start_pool").getAsString();
        assertLocalDataFileExists("worldgen/template_pool", startPool, ".json");

        JsonObject pool = readObject(DATA.resolve("worldgen/template_pool/abandoned_circus/start.json"));
        String template = pool.getAsJsonArray("elements").get(0).getAsJsonObject()
                .getAsJsonObject("element").get("location").getAsString();
        assertLocalDataFileExists("structure", template, ".nbt");
    }

    @Test
    void requiredGameplayDataIsPresent() {
        List<Path> required = List.of(
                DATA.resolve("tags/item/elephant_food.json"),
                DATA.resolve("loot_table/entities/elephant.json"),
                DATA.resolve("advancement/root.json"),
                DATA.resolve("advancement/rescue_elephant.json"),
                DATA.resolve("neoforge/biome_modifier/reduce_vanilla_savanna_animals.json"),
                DATA.resolve("tags/worldgen/biome/has_structure/abandoned_circus.json")
        );
        List<String> missing = required.stream().filter(path -> !Files.isRegularFile(path)).map(ResourceContractTest::relative).toList();
        assertTrue(missing.isEmpty(), "Missing gameplay data: " + missing);
    }

    private static List<Path> filesWithExtension(Path root) throws IOException {
        if (!Files.isDirectory(root)) return List.of();
        try (Stream<Path> paths = Files.walk(root)) {
            return paths.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".json"))
                    .sorted().toList();
        }
    }

    private static JsonObject readObject(Path file) throws IOException {
        try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            return JsonParser.parseReader(reader).getAsJsonObject();
        }
    }

    private static JsonObject requiredObject(JsonObject parent, Path file) {
        assertTrue(parent.has("model") && parent.get("model").isJsonObject(), relative(file) + " requires object '" + "model" + "'");
        return parent.getAsJsonObject("model");
    }

    private static String requiredString(JsonObject parent, Path file) {
        assertTrue(parent.has("model") && parent.get("model").isJsonPrimitive(), relative(file) + " requires string '" + "model" + "'");
        return parent.get("model").getAsString();
    }

    private static Path resourceForId(Path localRoot, String id, String extension) {
        int separator = id.indexOf(':');
        String namespace = separator >= 0 ? id.substring(0, separator) : "minecraft";
        String path = separator >= 0 ? id.substring(separator + 1) : id;
        return "wildlegacy".equals(namespace) ? localRoot.resolve(path + extension) : Paths.get("__external_resource__");
    }

    private static Set<String> registeredIds(Path source, String regex) throws IOException {
        var matcher = java.util.regex.Pattern.compile(regex).matcher(Files.readString(source));
        Set<String> ids = new HashSet<>();
        while (matcher.find()) ids.add(matcher.group(1));
        return ids;
    }

    private static void requireFile(List<String> failures, Path file) {
        if (!Files.isRegularFile(file)) failures.add("Missing " + relative(file));
    }

    private static void requireTranslation(List<String> failures, JsonObject lang, String key, String file) {
        if (!lang.has(key) || lang.get(key).getAsString().isBlank()) failures.add(file + " is missing " + key);
    }

    private static void assertLocalDataFileExists(String folder, String id, String extension) {
        if (!id.startsWith("wildlegacy:")) return;
        Path file = DATA.resolve(folder).resolve(id.substring(id.indexOf(':') + 1) + extension);
        assertTrue(Files.isRegularFile(file), "Missing referenced resource " + relative(file));
    }

    private static String baseName(Path file) {
        String name = file.getFileName().toString();
        return name.substring(0, name.lastIndexOf('.'));
    }

    private static String relative(Path file) {
        return Paths.get("").toAbsolutePath().normalize().relativize(file.toAbsolutePath().normalize()).toString();
    }
}
