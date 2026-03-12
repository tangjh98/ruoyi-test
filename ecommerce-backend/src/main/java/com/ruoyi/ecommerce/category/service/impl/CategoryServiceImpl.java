package com.ruoyi.ecommerce.category.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.ecommerce.category.entity.Category;
import com.ruoyi.ecommerce.category.mapper.CategoryMapper;
import com.ruoyi.ecommerce.category.service.CategoryService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 商品分类服务实现类
 * 
 * @author ruoyi
 */
@Slf4j
@Service
public class CategoryServiceImpl extends ServiceImpl<CategoryMapper, Category> implements CategoryService {

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public List<Category> selectCategoryTree() {
        // 查询所有启用状态的分
        List<Category> categories = baseMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));

        // 构建树形结构
        return buildCategoryTree(categories, 0L);
    }

    @Override
    public Category selectCategoryById(Long categoryId) {
        Category category = baseMapper.selectById(categoryId);
        if (category == null) {
            throw new ServiceException("分类不存在");
        }

        // 查询子分类
        List<Category> children = baseMapper.selectList(new LambdaQueryWrapper<Category>()
                .eq(Category::getParentId, categoryId)
                .eq(Category::getStatus, 1)
                .orderByAsc(Category::getSort));

        category.setChildren(children);
        category.setHasChildren(CollUtil.isNotEmpty(children));

        return category;
    }

    @Override
    public List<Category> selectEnabledCategories() {
        return categoryMapper.selectEnabledCategories();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertCategory(Category category) {
        // 检查父分类是否存在
        if (category.getParentId() != null && category.getParentId() != 0L) {
            Category parent = baseMapper.selectById(category.getParentId());
            if (parent == null) {
                throw new ServiceException("父分类不存在");
            }
            // 如果父分类已禁用，不允许添加子分类
            if (parent.getStatus() != 1) {
                throw new ServiceException("父分类已禁用");
            }
        }

        // 设置创建人信息
        category.setCreateBy("admin");
        category.setCreateTime(null); // MyBatis-Plus 会自动填充

        return baseMapper.insert(category) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateCategory(Category category) {
        Category oldCategory = baseMapper.selectById(category.getCategoryId());
        if (oldCategory == null) {
            throw new ServiceException("分类不存在");
        }

        // 更新分类信息
        category.setUpdateTime(null);
        category.setUpdateBy("admin");

        int rows = baseMapper.updateById(category);

        // 如果修改了父分类，需要检查新的父分类是否存在
        if (category.getParentId() != null && category.getParentId() != oldCategory.getParentId()) {
            Category newParent = baseMapper.selectById(category.getParentId());
            if (newParent != null && newParent.getStatus() != 1) {
                // 回滚
                baseMapper.updateById(oldCategory);
                throw new ServiceException("新的父分类已禁用");
            }
        }

        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategoryById(Long categoryId) {
        Category category = baseMapper.selectById(categoryId);
        if (category == null) {
            throw new ServiceException("分类不存在");
        }

        // 检查是否有子分类
        Integer count = categoryMapper.countChildren(categoryId);
        if (count > 0) {
            throw new ServiceException("该分类下还有子分类，无法删除");
        }

        return baseMapper.deleteById(categoryId) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteCategoriesByIds(Long[] categoryIds) {
        if (CollUtil.isEmpty(categoryIds)) {
            throw new ServiceException("请选择要删除的分类");
        }

        for (Long categoryId : categoryIds) {
            deleteCategoryById(categoryId);
        }

        return true;
    }

    /**
     * 构建树形结构
     * 
     * @param categories 所有分类
     * @param parentId  父分类 ID
     * @return 子分类列表
     */
    private List<Category> buildCategoryTree(List<Category> categories, Long parentId) {
        List<Category> tree = new ArrayList<>();

        for (Category category : categories) {
            if (category.getParentId().equals(parentId)) {
                List<Category> children = buildCategoryTree(categories, category.getCategoryId());
                category.setChildren(children);
                category.setHasChildren(CollUtil.isNotEmpty(children));
                tree.add(category);
            }
        }

        return tree;
    }

}
