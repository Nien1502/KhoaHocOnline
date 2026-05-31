package SpringBootBE.BackEnd.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DTO cho Course - trả về client với số lượng học viên đã đăng ký
 * Dùng cho Social Proof - hiển thị "120 học viên đã đăng ký"
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDTO {
    private Integer id;
    private String courseName;
    private String description;
    private BigDecimal price;
    private String image;
    private LocalDateTime createdAt;
    private Integer categoryId;
    private String categoryName;
    
    // Social Proof
    private Integer enrollmentCount;  // Số học viên đã đăng ký
}
