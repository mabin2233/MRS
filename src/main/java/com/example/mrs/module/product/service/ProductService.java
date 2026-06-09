package com.example.mrs.module.product.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.mrs.module.product.dto.ProductRequest;
import com.example.mrs.module.product.entity.Product;

import java.util.Map;

public interface ProductService extends IService<Product> {

    IPage<Product> pageProducts(int page, int size, Long categoryId, String keyword);

    void addProduct(ProductRequest request);

    void updateProduct(Long id, ProductRequest request);

    Map<Long, String> getCategoryMap();
}
