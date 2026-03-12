package com.ruoyi.ecommerce.category.entity;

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
import java.util.ArrayList;
import java.util.List;

/**
 * 商品分类实体类
 * 
 * @author ruoyi
 */
@Data
@EqualsAndHashCode(callSuper = true)
@Accessors(chain = true)
@TableName("ecy_category")
@ApiModel(value = "Category", description = "商品分类")
public class Category extends BaseEntity implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty(value = "分类 ID")
    @TableId(value = "category_id", type = IdType.AUTO)
    private Long categoryId;

    @ApiModelProperty(value = "父分类 ID，0 表示根分类")
    @TableField("parent_id")
    private Long parentId;

    @ApiModelProperty(value = "分类名称")
    @TableField("name")
    private String name;

    @ApiModelProperty(value = "分类图标")
    @TableField("icon")
    private String icon;

    @ApiModelProperty(value = "排序，数字越大越靠前")
    @TableField("sort")
    private Integer sort;

    @ApiModelProperty(value = "状态 1-启用 0-禁用")
    @TableField("status")
    private Integer status;

    @ApiModelProperty(value = "创建时间")
    @TableField(value = "created_time", exist = false)
    private String createdTime;

    @ApiModelProperty(value = "更新时间")
    @TableField(value = "updated_time", exist = false)
    private String updatedTime;

    // 扩展字段：子分类列表 (用于树形结构)
    @TableField(exist = false)
    private List<Category> children = new ArrayList<>();

    // 扩展字段：是否有子分类
    @TableField(exist = false)
    private Boolean hasChildren;

}
