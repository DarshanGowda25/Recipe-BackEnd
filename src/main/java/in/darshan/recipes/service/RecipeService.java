package in.darshan.recipes.service;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import in.darshan.recipes.entity.Recipe;
import in.darshan.recipes.response.RecipeResponse;

import java.util.Map;

public interface RecipeService {
    

    Page<RecipeResponse> getAllRecipesResponse(Pageable pageable); // Add this

    Page<RecipeResponse> searchRecipesResponse(Map<String, String> filters, Pageable pageable);
    void loadDataFromJson();
}
