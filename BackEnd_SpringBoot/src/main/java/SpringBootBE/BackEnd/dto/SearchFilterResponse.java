package SpringBootBE.BackEnd.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO cho Search/Filter response
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchFilterResponse {
    
    /**
     * Danh sách khóa học (với enrollment count)
     */
    private List<CourseDTO> courses;
    
    /**
     * Tổng số khóa học tìm được
     */
    private Long totalCount;
    
    /**
     * Số trang hiện tại
     */
    private Integer currentPage;
    
    /**
     * Tổng số trang
     */
    private Integer totalPages;
    
    /**
     * Số item trên trang
     */
    private Integer pageSize;
}
