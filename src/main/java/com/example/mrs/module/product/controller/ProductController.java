package com.example.mrs.module.product.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.example.mrs.common.PageResult;
import com.example.mrs.common.Result;
import com.example.mrs.module.product.dto.ProductRequest;
import com.example.mrs.module.product.entity.Product;
import com.example.mrs.module.product.entity.ProductCategory;
import com.example.mrs.module.product.service.ProductCategoryService;
import com.example.mrs.module.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@Tag(name = "商品管理")
@RestController
@RequestMapping("/api/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final ProductCategoryService categoryService;

    @Operation(summary = "商品分类列表")
    @GetMapping("/category/list")
    public Result<List<ProductCategory>> categoryList() {
        return Result.ok(categoryService.list());
    }

    @Operation(summary = "添加分类")
    @PostMapping("/category")
    public Result<Void> addCategory(@RequestBody ProductCategory category) {
        categoryService.save(category);
        return Result.ok();
    }

    @Operation(summary = "删除分类")
    @DeleteMapping("/category/{id}")
    public Result<Void> deleteCategory(@PathVariable Long id) {
        categoryService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "分类映射")
    @GetMapping("/category/map")
    public Result<Map<Long, String>> categoryMap() {
        return Result.ok(productService.getCategoryMap());
    }

    @Operation(summary = "商品列表")
    @GetMapping("/list")
    public Result<PageResult<Product>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        IPage<Product> result = productService.pageProducts(page, size, categoryId, keyword);
        return Result.ok(PageResult.of(result));
    }

    @Operation(summary = "新增商品")
    @PostMapping
    public Result<Void> add(@Valid @RequestBody ProductRequest request) {
        productService.addProduct(request);
        return Result.ok();
    }

    @Operation(summary = "编辑商品")
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody ProductRequest request) {
        productService.updateProduct(id, request);
        return Result.ok();
    }

    @Operation(summary = "删除商品")
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        productService.removeById(id);
        return Result.ok();
    }

    @Operation(summary = "商品搜索(收银用)")
    @GetMapping("/search")
    public Result<List<Product>> search(@RequestParam String keyword) {
        IPage<Product> result = productService.pageProducts(1, 20, null, keyword);
        return Result.ok(result.getRecords());
    }
}
