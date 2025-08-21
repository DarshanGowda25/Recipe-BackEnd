package in.darshan.recipes.controller;

import in.darshan.recipes.entity.Recipe;
import in.darshan.recipes.response.RecipeResponse;
import in.darshan.recipes.service.RecipeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/recipes")
@CrossOrigin(origins = "*")
public class RecipeController {
    
    @Autowired
    private RecipeService recipeService;
    
    @GetMapping
    public ResponseEntity<Map<String, Object>> getAllRecipes(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        
        Pageable pageable = PageRequest.of(page - 1, limit, Sort.by("rating").descending());
        Page<RecipeResponse> recipePage = recipeService.getAllRecipesResponse(pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", recipePage.getContent());
        
        return ResponseEntity.ok(response);
    }
    @GetMapping("/search")
    public ResponseEntity<Map<String, Object>> searchRecipes(
            @RequestParam Map<String, String> filters,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int limit) {
        
        Pageable pageable = PageRequest.of(page - 1, limit);
        Page<RecipeResponse> recipePage = recipeService.searchRecipesResponse(filters, pageable);
        
        Map<String, Object> response = new HashMap<>();
        response.put("data", recipePage.getContent());
        
        return ResponseEntity.ok(response);
    }
}