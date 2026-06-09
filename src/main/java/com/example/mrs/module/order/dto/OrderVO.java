package com.example.mrs.module.order.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long memberId;
    private String memberName;
    private BigDecimal totalAmount;
    private BigDecimal discountAmount;
    private BigDecimal paidAmount;
    private String payType;
    private Integer pointsUsed;
    private String status;
    private LocalDateTime createTime;
    private List<OrderDetailVO> details;

    @Data
    public static class OrderDetailVO {
        private String itemType;
        private String itemName;
        private Integer quantity;
        private BigDecimal price;
        private BigDecimal subtotal;
    }
}
