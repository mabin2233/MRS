package com.example.mrs.module.product.service.impl;

import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.common.BusinessException;
import com.example.mrs.module.product.dto.ProductRequest;
import com.example.mrs.module.product.entity.Product;
import com.example.mrs.module.product.entity.ProductCategory;
import com.example.mrs.module.product.mapper.ProductCategoryMapper;
import com.example.mrs.module.product.mapper.ProductMapper;
import com.example.mrs.module.product.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    private final ProductCategoryMapper categoryMapper;

    @Override
    public IPage<Product> pageProducts(int page, int size, Long categoryId, String keyword) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>()
                .orderByDesc(Product::getCreateTime);
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        if (StrUtil.isNotBlank(keyword)) {
            wrapper.and(w -> w.like(Product::getName, keyword)
                    .or().like(Product::getBarcode, keyword));
        }
        return this.page(new Page<>(page, size), wrapper);
    }

    @Override
    public void addProduct(ProductRequest request) {
        Product p = new Product();
        p.setCategoryId(request.getCategoryId());
        p.setName(request.getName());
        p.setBarcode(request.getBarcode());
        p.setPrice(request.getPrice());
        p.setCostPrice(request.getCostPrice());
        p.setStock(request.getStock() != null ? request.getStock() : 0);
        p.setUnit(request.getUnit());
        p.setImage(request.getImage());
        p.setStatus(request.getStatus() != null ? request.getStatus() : 1);
        this.save(p);
    }

    @Override
    public void updateProduct(Long id, ProductRequest request) {
        Product p = this.getById(id);
        if (p == null) throw new BusinessException("商品不存在");
        p.setCategoryId(request.getCategoryId());
        p.setName(request.getName());
        p.setBarcode(request.getBarcode());
        p.setPrice(request.getPrice());
        p.setCostPrice(request.getCostPrice());
        p.setStock(request.getStock());
        p.setUnit(request.getUnit());
        p.setImage(request.getImage());
        p.setStatus(request.getStatus());
        this.updateById(p);
    }

    @Override
    public Map<Long, String> getCategoryMap() {
        List<ProductCategory> list = categoryMapper.selectList(null);
        return list.stream().collect(Collectors.toMap(ProductCategory::getId, ProductCategory::getName));
    }
}
