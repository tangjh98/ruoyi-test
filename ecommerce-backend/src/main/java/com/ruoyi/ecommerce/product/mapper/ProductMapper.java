package com.ruoyi.ecommerce.product.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ecommerce.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品 Mapper 接口
 * 
 * @author ruoyi
 */
@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 分页查询商品列表 (带分类信息)
     * 
     * @param productName 商品名称
     * @param categoryId  分类 ID
     * @param status      状态
     * @return 商品列表
     */
    List<Product> selectProductList(
            @Param("productName") String productName,
            @Param("categoryId") Long categoryId,
            @Param("status") Integer status
    );

    /**
     * 查询商品详情 (包含分类名称)
     * 
     * @param productId 商品 ID
     * @return 商品详情
     */
    Product selectProductDetail(@Param("productId") Long productId);

    /**
     * 根据分类 ID 查询商品
     * 
     * @param categoryId 分类 ID
     * @return 商品列表
     */
    List<Product> selectProductsByCategory(@Param("categoryId") Long categoryId);

    /**
     * 查询商品销量统计
     * 
     * @return 销售排行商品
     */
    List<Product> selectSalesRanking(@Param("limit") Integer limit);

    /**
     * 更新商品销量
     * 
     * @param productId 商品 ID
     * @param quantity  销售数量
     * @return 影响行数
     */
    int updateSales(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 查询上架商品数量
     * 
     * @return 商品数量
     */
    Integer countOnShelf();

    /**
     * 根据 SKU ID 查询商品
     * 
     * @param skuId SKU ID
     * @return 商品信息
     */
    Product selectProductBySkuId(@Param("skuId") Long skuId);

}
