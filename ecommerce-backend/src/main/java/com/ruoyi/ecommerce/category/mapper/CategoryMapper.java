package com.ruoyi.ecommerce.category.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ruoyi.ecommerce.category.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 商品分类 Mapper 接口
 * 
 * @author ruoyi
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {

    /**
     * 查询所有启用的分类 (用于下拉框)
     * 
     * @return 分类列表
     */
    List<Category> selectEnabledCategories();

    /**
     * 查询树形结构分类
     * 
     * @return 根分类列表 (parentId=0)
     */
    List<Category> selectCategoryTree();

    /**
     * 查询指定分类的详细信息 (包含子分类)
     * 
     * @param categoryId 分类 ID
     * @return 分类详细信息
     */
    Category selectCategoryWithChildren(@Param("categoryId") Long categoryId);

    /**
     * 检查是否有子分类
     * 
     * @param parentId 父分类 ID
     * @return 子分类数量
     */
    Integer countChildren(@Param("parentId") Long parentId);

}
