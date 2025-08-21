package in.darshan.recipes.service.implementation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import in.darshan.recipes.entity.Recipe;
import in.darshan.recipes.repository.RecipeRepository;
import in.darshan.recipes.response.RecipeResponse;
import in.darshan.recipes.service.RecipeService;
import com.fasterxml.jackson.databind.JsonNode;

import java.util.Map;

@Service
public class RecipeServiceImpl implements RecipeService {
    
    @Autowired
    private RecipeRepository recipeRepository;
    
    @Override
    public Page<RecipeResponse> getAllRecipesResponse(Pageable pageable) {
        Page<Recipe> recipePage = recipeRepository.findAllByOrderByRatingDesc(pageable);
        return recipePage.map(this::convertToResponse);
    }


    @Override
    public Page<RecipeResponse> searchRecipesResponse(Map<String, String> filters, Pageable pageable) {
        String title = filters.get("title");
        String cuisine = filters.get("cuisine");
        
        // Rating filtering
        Float minRating = null;
        Float maxRating = null;
        if (filters.containsKey("rating")) {
            String ratingFilter = filters.get("rating");
            minRating = parseMinFloatValue(ratingFilter);
            maxRating = parseMaxFloatValue(ratingFilter);
        }
        
        // Total time filtering
        Integer maxTotalTime = null;
        if (filters.containsKey("total_time")) {
            String timeFilter = filters.get("total_time");
            maxTotalTime = parseMaxIntegerValue(timeFilter);
        }
        
        // Calories filtering
        Integer minCalories = null;
        Integer maxCalories = null;
        if (filters.containsKey("calories")) {
            String caloriesFilter = filters.get("calories");
            minCalories = parseMinIntegerValue(caloriesFilter);
            maxCalories = parseMaxIntegerValue(caloriesFilter);
        }
        
        Page<Recipe> recipePage = recipeRepository.searchRecipes(
                title, cuisine, minRating, maxRating, maxTotalTime, 
                minCalories, maxCalories, pageable
            );
            return recipePage.map(this::convertToResponse);
    }
    
    private Float parseMinFloatValue(String filter) {
        if (filter == null || filter.equalsIgnoreCase("NaN")) return null;
        
        try {
            if (filter.startsWith(">=")) {
                return Float.parseFloat(filter.substring(2));
            } else if (filter.startsWith(">")) {
                return Float.parseFloat(filter.substring(1)) + 0.1f;
            } else if (filter.startsWith("=")) {
                return Float.parseFloat(filter.substring(1));
            } else if (!filter.startsWith("<")) {
                return Float.parseFloat(filter);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
    
    private Float parseMaxFloatValue(String filter) {
        if (filter == null || filter.equalsIgnoreCase("NaN")) return null;
        
        try {
            if (filter.startsWith("<=")) {
                return Float.parseFloat(filter.substring(2));
            } else if (filter.startsWith("<")) {
                return Float.parseFloat(filter.substring(1)) - 0.1f;
            } else if (filter.startsWith("=")) {
                return Float.parseFloat(filter.substring(1));
            } else if (!filter.startsWith(">")) {
                return Float.parseFloat(filter);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
    
    private Integer parseMinIntegerValue(String filter) {
        if (filter == null || filter.equalsIgnoreCase("NaN")) return null;
        
        try {
            if (filter.startsWith(">=")) {
                return Integer.parseInt(filter.substring(2));
            } else if (filter.startsWith(">")) {
                return Integer.parseInt(filter.substring(1)) + 1;
            } else if (filter.startsWith("=")) {
                return Integer.parseInt(filter.substring(1));
            } else if (!filter.startsWith("<")) {
                return Integer.parseInt(filter);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
    
    private Integer parseMaxIntegerValue(String filter) {
        if (filter == null || filter.equalsIgnoreCase("NaN")) return null;
        
        try {
            if (filter.startsWith("<=")) {
                return Integer.parseInt(filter.substring(2));
            } else if (filter.startsWith("<")) {
                return Integer.parseInt(filter.substring(1)) - 1;
            } else if (filter.startsWith("=")) {
                return Integer.parseInt(filter.substring(1));
            } else if (!filter.startsWith(">")) {
                return Integer.parseInt(filter);
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return null;
    }
    
  
    
   
    
    private RecipeResponse convertToResponse(Recipe recipe) {
        RecipeResponse response = new RecipeResponse();
        response.setId(recipe.getId());
        response.setTitle(recipe.getTitle());
        response.setCuisine(recipe.getCuisine());
        response.setRating(recipe.getRating());
        response.setPrepTime(recipe.getPrepTime());
        response.setCookTime(recipe.getCookTime());
        response.setTotalTime(recipe.getTotalTime());
        response.setDescription(recipe.getDescription());
        response.setNutrients(RecipeResponse.parseNutrients(recipe.getNutrients()));
        response.setServes(recipe.getServes());
        return response;
    }


	@Override
	public void loadDataFromJson() {
		// TODO Auto-generated method stub
		
	}
}
