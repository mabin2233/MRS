package com.example.mrs.module.product.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.product.dto.ServiceItemRequest;
import com.example.mrs.module.product.entity.ServiceItem;
import com.example.mrs.module.product.entity.ServicePrice;

import java.util.List;

public interface ServiceItemService extends IService<ServiceItem> {

    void addService(ServiceItemRequest request);

    void updateService(Long id, ServiceItemRequest request);

    List<ServicePrice> getPrices(Long serviceId);

    void savePrices(Long serviceId, List<ServicePrice> prices);
}
