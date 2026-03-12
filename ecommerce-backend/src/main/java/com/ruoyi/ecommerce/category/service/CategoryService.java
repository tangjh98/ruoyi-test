package com.ruoyi.ecommerce.category.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ruoyi.ecommerce.category.entity.Category;

import java.util.List;

/**
 * 商品分类服务接口
 * 
 * @author ruoyi
 */
public interface CategoryService extends IService<Category> {

    /**
     * 查询分类树形结构
     * 
     * @return 根分类列表
     */
    List<Category> selectCategoryTree();

    /**
     * 查询分类详情 (包含子分类)
     * 
     * @param categoryId 分类 ID
     * @return 分类详细信息
     */
    Category selectCategoryById(Long categoryId);

    /**
     * 查询所有启用的分类 (用于下拉框)
     * 
     * @return 分类列表
     */
    List<Category> selectEnabledCategories();

    /**
     * 新增分类
     * 
     * @param category 分类信息
     * @return 结果
     */
    boolean insertCategory(Category category);

    /**
     * 修改分类
     * 
     * @param category 分类信息
     * @return 结果
     */
    boolean updateCategory(Category category);

    /**
     * 删除分类 (如果存在子分类则不允许删除)
     * 
     * @param categoryId 分类 ID
     * @return 结果
     */
    boolean deleteCategoryById(Long categoryId);

    /**
     * 批量删除分类
     * 
     * @param categoryIds 分类 IDs
     * @return 结果
     */
    boolean deleteCategoriesByIds(Long[] categoryIds);

}
