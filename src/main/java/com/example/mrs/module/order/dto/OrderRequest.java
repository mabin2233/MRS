package com.example.mrs.module.order.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class OrderRequest {
    @NotNull(message = "会员ID不能为空")
    private Long memberId;

    @NotNull(message = "订单明细不能为空")
    private List<OrderItem> items;

    private String payType;
    private Integer pointsUsed;
    private BigDecimal cashAmount;

    @Data
    public static class OrderItem {
        private String itemType;
        private Long itemId;
        private String itemName;
        private Integer quantity;
        private BigDecimal price;
    }
}
