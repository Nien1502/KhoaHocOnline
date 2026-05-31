package SpringBootBE.BackEnd.dto;

import lombok.Data;

import java.util.List;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Data
public class MomoPaymentRequest {

    @NotNull
    private Integer userId;

    @NotEmpty
    private List<Integer> courseIds;

    @NotNull
    @Positive
    private Long amount;

    @NotBlank
    private String orderInfo;

    private String extraData;

    /** Mã giảm giá (tuỳ chọn). Nếu hợp lệ, tổng tiền sẽ được giảm tương ứng. */
    private String couponCode;
}