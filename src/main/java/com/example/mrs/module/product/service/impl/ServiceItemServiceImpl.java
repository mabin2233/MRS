package com.example.mrs.module.product.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.product.dto.ServiceItemRequest;
import com.example.mrs.module.product.entity.ServiceItem;
import com.example.mrs.module.product.entity.ServicePrice;
import com.example.mrs.module.product.mapper.ServiceItemMapper;
import com.example.mrs.module.product.mapper.ServicePriceMapper;
import com.example.mrs.module.product.service.ServiceItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ServiceItemServiceImpl extends ServiceImpl<ServiceItemMapper, ServiceItem>
        implements ServiceItemService {

    private final ServicePriceMapper priceMapper;

    @Override
    public void addService(ServiceItemRequest request) {
        ServiceItem item = new ServiceItem();
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        item.setDuration(request.getDuration());
        item.setDescription(request.getDescription());
        item.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        this.save(item);
    }

    @Override
    public void updateService(Long id, ServiceItemRequest request) {
        ServiceItem item = this.getById(id);
        if (item == null) throw new BusinessException("服务项目不存在");
        item.setName(request.getName());
        item.setPrice(request.getPrice());
        item.setDuration(request.getDuration());
        item.setDescription(request.getDescription());
        item.setStatus(request.getStatus());
        this.updateById(item);
    }

    @Override
    public List<ServicePrice> getPrices(Long serviceId) {
        return priceMapper.selectList(
                new LambdaQueryWrapper<ServicePrice>().eq(ServicePrice::getServiceId, serviceId));
    }

    @Override
    @Transactional
    public void savePrices(Long serviceId, List<ServicePrice> prices) {
        priceMapper.delete(new LambdaQueryWrapper<ServicePrice>()
                .eq(ServicePrice::getServiceId, serviceId));
        for (ServicePrice sp : prices) {
            sp.setServiceId(serviceId);
            priceMapper.insert(sp);
        }
    }
}
