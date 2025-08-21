package in.darshan.recipes.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "recipes")
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Recipe {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String cuisine;
    private String title;
    private Float rating;
    private Integer prepTime;
    private Integer cookTime;
    private Integer totalTime;
    
    @Column(length = 1000)
    private String description;
    
    @JdbcTypeCode(SqlTypes.JSON)
    private String nutrients;
    
    private String serves;


}
