package SpringBootBE.BackEnd.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO cho Search/Filter request - người dùng sẽ gửi lên các filter này
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchFilterRequest {
    
    /**
     * Từ khóa tìm kiếm (tên khóa học, mô tả)
     */
    private String keyword;
    
    /**
     * ID danh mục (filter by category)
     */
    private Integer categoryId;
    
    /**
     * Giá tối thiểu (min price)
     */
    private Double minPrice;
    
    /**
     * Giá tối đa (max price)
     */
    private Double maxPrice;
    
    /**
     * Sắp xếp: "price-asc", "price-desc", "newest", "enrollment-desc"
     */
    private String sortBy;  // mặc định: "newest"
    
    /**
     * Số trang (pagination)
     */
    private Integer page = 0;
    
    /**
     * Số item trên trang
     */
    private Integer pageSize = 20;
}
