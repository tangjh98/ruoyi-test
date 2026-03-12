package com.ruoyi.ecommerce.product.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.ecommerce.product.entity.Product;

import java.util.List;

/**
 * 商品服务接口
 * 
 * @author ruoyi
 */
public interface ProductService extends IService<Product> {

    /**
     * 分页查询商品列表
     * 
     * @param pageNum  页码
     * @param pageSize 每页数量
     * @param productName 商品名称 (可选)
     * @param categoryId 分类 ID(可选)
     * @param status   状态 (可选)
     * @return 分页结果
     */
    Page<Product> selectProductPage(
            int pageNum,
            int pageSize,
            String productName,
            Long categoryId,
            Integer status
    );

    /**
     * 查询商品详情 (包含分类名称)
     * 
     * @param productId 商品 ID
     * @return 商品详情
     */
    Product selectProductDetail(Long productId);

    /**
     * 查询分类下的所有商品
     * 
     * @param categoryId 分类 ID
     * @return 商品列表
     */
    List<Product> selectProductsByCategory(Long categoryId);

    /**
     * 查询热销商品排行
     * 
     * @param limit 数量限制
     * @return 热销商品列表
     */
    List<Product> selectSalesRanking(Integer limit);

    /**
     * 新增商品
     * 
     * @param product 商品信息
     * @return 结果
     */
    boolean insertProduct(Product product);

    /**
     * 修改商品
     * 
     * @param product 商品信息
     * @return 结果
     */
    boolean updateProduct(Product product);

    /**
     * 删除商品 (单个)
     * 
     * @param productId 商品 ID
     * @return 结果
     */
    boolean deleteProductById(Long productId);

    /**
     * 批量删除商品
     * 
     * @param productIds 商品 IDs
     * @return 结果
     */
    boolean deleteProductsByIds(Long[] productIds);

    /**
     * 上架商品
     * 
     * @param productId 商品 ID
     * @return 结果
     */
    boolean onShelf(Long productId);

    /**
     * 下架商品
     * 
     * @param productId 商品 ID
     * @return 结果
     */
    boolean offShelf(Long productId);

    /**
     * 更新商品销量
     * 
     * @param productId 商品 ID
     * @param quantity  销售数量
     * @return 结果
     */
    boolean updateSales(Long productId, Integer quantity);

    /**
     * 搜索商品 (关键词搜索)
     * 
     * @param keyword 关键词
     * @return 商品列表
     */
    List<Product> searchProducts(String keyword);

    /**
     * 根据 SKU ID 查询商品
     * 
     * @param skuId SKU ID
     * @return 商品信息
     */
    Product getProductBySkuId(Long skuId);

}
