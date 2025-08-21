package in.darshan.recipes.response;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;

@Data
public class RecipeResponse {
    private Long id;
    private String title;
    private String cuisine;
    private Float rating;
    
    @JsonProperty("prep_time")
    private Integer prepTime;
    
    @JsonProperty("cook_time")
    private Integer cookTime;
    
    @JsonProperty("total_time")
    private Integer totalTime;
    
    private String description;
    private JsonNode nutrients;
    private String serves;

    // Helper method to convert JSON string to JsonNode
    public static JsonNode parseNutrients(String nutrientsJson) {
        if (nutrientsJson == null || nutrientsJson.trim().isEmpty()) {
            return null;
        }
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readTree(nutrientsJson);
        } catch (Exception e) {
            return null;
        }
    }
}