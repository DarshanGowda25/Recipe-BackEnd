package in.darshan.recipes.util;

import com.fasterxml.jackson.core.json.JsonReadFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import in.darshan.recipes.entity.Recipe;
import in.darshan.recipes.repository.RecipeRepository;
import org.springframework.context.event.EventListener;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.boot.context.event.ApplicationReadyEvent;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Service
public class DataLoadingService {

    private final RecipeRepository recipeRepository;

    // ObjectMapper with NaN/Infinity allowed
    private final ObjectMapper mapper = new ObjectMapper()
            .configure(JsonReadFeature.ALLOW_NON_NUMERIC_NUMBERS.mappedFeature(), true);

    public DataLoadingService(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void onReady() {
        try {
            if (recipeRepository.count() == 0) {
                loadRecipesFromJson();
            } else {
                System.out.println("✅ Recipes already present. Skipping import.");
            }
        } catch (Exception e) {
            System.err.println("❌ Error loading recipe data: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void loadRecipesFromJson() throws Exception {
        ClassPathResource resource = new ClassPathResource("US_recipes.json");
        if (!resource.exists()) {
            throw new IllegalStateException("US_recipes.json not found in resources.");
        }

        List<Recipe> recipes = new ArrayList<>();

        try (InputStream is = resource.getInputStream()) {
            JsonNode root;
            try {
                // Try parsing as a whole JSON
                root = mapper.readTree(is);
            } catch (Exception ex) {
                // If parsing whole file fails, assume NDJSON (line by line)
                System.out.println("⚠ Detected NDJSON format, switching to line-by-line parsing...");
                recipes = parseNdjson(resource);
                saveRecipes(recipes);
                return;
            }

            if (root.isObject()) {
                // Handle object with numeric keys (like "0", "1", "2")
                Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
                while (fields.hasNext()) {
                    Map.Entry<String, JsonNode> entry = fields.next();
                    JsonNode recipeNode = entry.getValue();
                    if (recipeNode.isObject()) {
                        recipes.add(toRecipe(recipeNode));
                    }
                }
            } else if (root.isArray()) {
                // Handle array format
                for (JsonNode node : root) {
                    recipes.add(toRecipe(node));
                }
            } else {
                throw new IllegalStateException("Unsupported JSON format in US_recipes.json");
            }

            saveRecipes(recipes);
        }
    }

    private List<Recipe> parseNdjson(ClassPathResource resource) throws Exception {
        List<Recipe> recipes = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(resource.getInputStream()))) {
            String line;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                JsonNode node = mapper.readTree(line);
                recipes.add(toRecipe(node));
            }
        }
        return recipes;
    }

    private void saveRecipes(List<Recipe> recipes) {
        if (recipes.isEmpty()) {
            System.out.println("⚠ No recipes found in JSON file.");
            return;
        }
        recipeRepository.saveAll(recipes);
        System.out.println("✅ Successfully loaded " + recipes.size() + " recipes.");

        // Debugging output
        System.out.println("👉 Sample (first 3) recipes parsed:");
        recipes.stream().limit(3).forEach(r -> {
            System.out.println("   Title: " + r.getTitle());
            System.out.println("   Cuisine: " + r.getCuisine());
            System.out.println("   Rating: " + r.getRating());
            System.out.println("   Prep: " + r.getPrepTime() + " | Cook: " + r.getCookTime() + " | Total: " + r.getTotalTime());
            System.out.println("   Serves: " + r.getServes());
            System.out.println("   Nutrients: " + r.getNutrients());
            System.out.println("------------------------------------------------");
        });
    }

    private Recipe toRecipe(JsonNode node) {
        Recipe r = new Recipe();
        r.setCuisine(textOrNull(node, "cuisine"));
        r.setTitle(textOrNull(node, "title"));
        r.setRating(floatOrNull(node, "rating"));
        r.setPrepTime(intOrNull(node, "prep_time"));
        r.setCookTime(intOrNull(node, "cook_time"));
        r.setTotalTime(intOrNull(node, "total_time"));
        r.setDescription(textOrNull(node, "description"));
        r.setServes(textOrNull(node, "serves"));

        JsonNode nutrients = node.get("nutrients");
        r.setNutrients(nutrients != null && !nutrients.isNull() ? nutrients.toString() : "{}");

        return r;
    }

    private static String textOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        return (v == null || v.isNull()) ? null : v.asText();
    }

    private static Integer intOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull()) return null;

        try {
            if (v.isNumber()) {
                double val = v.doubleValue();
                if (Double.isNaN(val) || Double.isInfinite(val)) return null;
                return (int) val;
            }
            String s = v.asText();
            if ("NaN".equalsIgnoreCase(s) || "Infinity".equalsIgnoreCase(s) || "-Infinity".equalsIgnoreCase(s)) {
                return null;
            }
            return Integer.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }

    private static Float floatOrNull(JsonNode node, String field) {
        JsonNode v = node.get(field);
        if (v == null || v.isNull()) return null;

        try {
            if (v.isNumber()) {
                float val = v.floatValue();
                if (Float.isNaN(val) || Float.isInfinite(val)) return null;
                return val;
            }
            String s = v.asText();
            if ("NaN".equalsIgnoreCase(s) || "Infinity".equalsIgnoreCase(s) || "-Infinity".equalsIgnoreCase(s)) {
                return null;
            }
            return Float.valueOf(s);
        } catch (Exception e) {
            return null;
        }
    }
}