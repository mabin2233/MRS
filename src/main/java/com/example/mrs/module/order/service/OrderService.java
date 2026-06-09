package com.example.mrs.module.order.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mrs.module.order.dto.OrderRequest;
import com.example.mrs.module.order.dto.OrderVO;

public interface OrderService {

    IPage<OrderVO> pageOrders(int page, int size, String keyword);

    OrderVO createOrder(OrderRequest request);
}
