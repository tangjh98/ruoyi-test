package com.ruoyi.ecommerce.product.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.ecommerce.product.entity.Product;
import com.ruoyi.ecommerce.product.service.ProductService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品控制器
 * 
 * @author ruoyi
 */
@Slf4j
@RestController
@RequestMapping("/product")
@Api(tags = "商品管理")
public class ProductController extends BaseController {

    @Autowired
    private ProductService productService;

    @PreAuthorize("@ss.hasPermi('ecom:product:list')")
    @GetMapping("/page")
    @ApiOperation("分页查询商品列表")
    public AjaxResult page(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            Product product) {

        Page<Product> pageResult = productService.selectProductPage(
                pageNum,
                pageSize,
                product.getTitle(),
                product.getCategoryId(),
                product.getStatus()
        );

        return success(pageResult);
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:list')")
    @GetMapping("/list")
    @ApiOperation("查询商品列表 (不分页)")
    public AjaxResult list(Product product) {
        List<Product> products = productService.selectProductPage(1, Integer.MAX_VALUE, null, null, null).getRecords();
        return success(products);
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:query')")
    @GetMapping(value = "/{productId}")
    @ApiOperation("查询商品详情")
    public AjaxResult getProduct(@PathVariable Long productId) {
        Product product = productService.selectProductDetail(productId);
        return success(product);
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:add')")
    @PostMapping
    @ApiOperation("新增商品")
    public AjaxResult add(@Validated @RequestBody Product product) {
        if (!productService.insertProduct(product)) {
            return error("新增商品失败");
        }
        return success();
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:edit')")
    @PutMapping
    @ApiOperation("修改商品")
    public AjaxResult edit(@Validated @RequestBody Product product) {
        if (!productService.updateProduct(product)) {
            return error("修改商品失败");
        }
        return success();
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:remove')")
    @DeleteMapping(value = "/{productId}")
    @ApiOperation("删除商品")
    public AjaxResult remove(@PathVariable Long productId) {
        try {
            if (!productService.deleteProductById(productId)) {
                return error("删除商品失败");
            }
            return success();
        } catch (Exception e) {
            log.error("删除商品异常", e);
            return error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:remove')")
    @DeleteMapping
    @ApiOperation("批量删除商品")
    public AjaxResult removeIds(@RequestBody Long[] productIds) {
        try {
            if (!productService.deleteProductsByIds(productIds)) {
                return error("批量删除商品失败");
            }
            return success();
        } catch (Exception e) {
            log.error("批量删除商品异常", e);
            return error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:edit')")
    @PutMapping(value = "/{productId}/on-shelf")
    @ApiOperation("上架商品")
    public AjaxResult onShelf(@PathVariable Long productId) {
        try {
            if (!productService.onShelf(productId)) {
                return error("上架商品失败");
            }
            return success();
        } catch (Exception e) {
            log.error("上架商品异常", e);
            return error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:edit')")
    @PutMapping(value = "/{productId}/off-shelf")
    @ApiOperation("下架商品")
    public AjaxResult offShelf(@PathVariable Long productId) {
        try {
            if (!productService.offShelf(productId)) {
                return error("下架商品失败");
            }
            return success();
        } catch (Exception e) {
            log.error("下架商品异常", e);
            return error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:query')")
    @GetMapping("/ranking")
    @ApiOperation("查询热销商品排行")
    public AjaxResult ranking(@RequestParam(defaultValue = "10") Integer limit) {
        List<Product> products = productService.selectSalesRanking(limit);
        return success(products);
    }

    @PreAuthorize("@ss.hasPermi('ecom:product:query')")
    @GetMapping("/search")
    @ApiOperation("搜索商品")
    public AjaxResult search(@RequestParam String keyword) {
        List<Product> products = productService.searchProducts(keyword);
        return success(products);
    }

}
