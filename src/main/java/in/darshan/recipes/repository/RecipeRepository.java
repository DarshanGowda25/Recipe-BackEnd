package in.darshan.recipes.repository;

import in.darshan.recipes.entity.Recipe;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RecipeRepository extends JpaRepository<Recipe, Long> {
    
    Page<Recipe> findAllByOrderByRatingDesc(Pageable pageable);
    
    @Query(value = "SELECT * FROM recipes r WHERE " +
    	       "(:title IS NULL OR LOWER(r.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
    	       "(:cuisine IS NULL OR LOWER(r.cuisine) = LOWER(:cuisine)) AND " +
    	       "(:minRating IS NULL OR r.rating >= :minRating) AND " +
    	       "(:maxRating IS NULL OR r.rating <= :maxRating) AND " +
    	       "(:maxTotalTime IS NULL OR r.total_time <= :maxTotalTime) AND " +
    	       "(:minCalories IS NULL OR " +
    	       "CAST(JSON_UNQUOTE(JSON_EXTRACT(r.nutrients, '$.calories')) AS UNSIGNED) >= :minCalories) AND " +
    	       "(:maxCalories IS NULL OR " +
    	       "CAST(JSON_UNQUOTE(JSON_EXTRACT(r.nutrients, '$.calories')) AS UNSIGNED) <= :maxCalories)",
    	   nativeQuery = true)
    	Page<Recipe> searchRecipes(
    	    @Param("title") String title,
    	    @Param("cuisine") String cuisine,
    	    @Param("minRating") Float minRating,
    	    @Param("maxRating") Float maxRating,
    	    @Param("maxTotalTime") Integer maxTotalTime,
    	    @Param("minCalories") Integer minCalories,
    	    @Param("maxCalories") Integer maxCalories,
    	    Pageable pageable
    	);
}