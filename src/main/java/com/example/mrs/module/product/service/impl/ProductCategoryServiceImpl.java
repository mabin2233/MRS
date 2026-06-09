package com.example.mrs.module.product.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.mrs.module.product.entity.ProductCategory;
import com.example.mrs.module.product.mapper.ProductCategoryMapper;
import com.example.mrs.module.product.service.ProductCategoryService;
import org.springframework.stereotype.Service;

@Service
public class ProductCategoryServiceImpl extends ServiceImpl<ProductCategoryMapper, ProductCategory>
        implements ProductCategoryService {
}
