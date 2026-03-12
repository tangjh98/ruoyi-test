package com.ruoyi.ecommerce.product.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.ruoyi.common.core.web.domain.BaseEntity;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 商品实体类
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("ecy_product")
@ApiModel(value = "Product", description = "商品")
public class Product extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "商品 ID")
    @TableId(value = "product_id", type = IdType.AUTO)
    private Long productId;

    @ApiModelProperty(value = "分类 ID")
    @TableField("category_id")
    private Long categoryId;

    @ApiModelProperty(value = "商品标题")
    @TableField("title")
    private String title;

    @ApiModelProperty(value = "副标题")
    @TableField("subtitle")
    private String subtitle;

    @ApiModelProperty(value = "主图")
    @TableField("main_image")
    private String mainImage;

    @ApiModelProperty(value = "轮播图 [img1, img2, img3]")
    @TableField(value = "images", exist = false)
    private java.util.List<String> images;

    @ApiModelProperty(value = "商品详情 (富文本)")
    @TableField("description")
    private String description;

    @ApiModelProperty(value = "销售价格")
    @TableField("price")
    private BigDecimal price;

    @ApiModelProperty(value = "市场价")
    @TableField("market_price")
    private BigDecimal marketPrice;

    @ApiModelProperty(value = "库存")
    @TableField("stock")
    private Integer stock;

    @ApiModelProperty(value = "销量")
    @TableField("sales")
    private Integer sales;

    @ApiModelProperty(value = "状态 0-未上架 1-已上架 2-已下架")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "created_time", exist = false)
    private String createdTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "updated_time", exist = false)
    private String updatedTime;

    // 扩展字段：分类名称
    @TableField(exist = false)
    private String categoryName;

    // 扩展字段：SKU 数量
    @TableField(exist = false)
    private Integer skuCount;

    // 扩展字段：最低价格 (用于多 SKU 情况)
    @TableField(exist = false)
    private BigDecimal minPrice;

    // 扩展字段：最高价格 (用于多 SKU 情况)
    @TableField(exist = false)
    private BigDecimal maxPrice;

}
