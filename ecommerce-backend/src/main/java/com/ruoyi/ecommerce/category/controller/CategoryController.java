package com.ruoyi.ecommerce.category.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.ruoyi.common.core.web.controller.BaseController;
import com.ruoyi.common.core.web.domain.AjaxResult;
import com.ruoyi.common.core.utils.StringUtils;
import com.ruoyi.ecommerce.category.entity.Category;
import com.ruoyi.ecommerce.category.service.CategoryService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 商品分类控制器
 * 
 * @author ruoyi
 */
@Slf4j
@RestController
@RequestMapping("/category")
@Api(tags = "商品分类管理")
public class CategoryController extends BaseController {

    @Autowired
    private CategoryService categoryService;

    @PreAuthorize("@ss.hasPermi('ecom:category:list')")
    @GetMapping("/list")
    @ApiOperation("查询分类列表")
    public AjaxResult list(Category category) {
        List<Category> categories;

        // 如果是树形结构，使用 selectCategoryTree()
        if (StringUtils.isNull(category.getParentId())) {
            categories = categoryService.selectCategoryTree();
        } else {
            // 查询指定父分类下的子分类
            categories = categoryService.list(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Category>()
                    .eq(Category::getParentId, category.getParentId())
                    .eq(Category::getStatus, 1)
                    .orderByAsc(Category::getSort));
        }

        return success(categories);
    }

    @PreAuthorize("@ss.hasPermi('ecom:category:list')")
    @GetMapping("/enabled")
    @ApiOperation("查询所有启用的分类 (下拉框)")
    public AjaxResult enabledCategories() {
        List<Category> categories = categoryService.selectEnabledCategories();
        return success(categories);
    }

    @PreAuthorize("@ss.hasPermi('ecom:category:query')")
    @GetMapping(value = "/{categoryId}")
    @ApiOperation("查询分类详情")
    public AjaxResult getCategory(@PathVariable Long categoryId) {
        Category category = categoryService.selectCategoryById(categoryId);
        return success(category);
    }

    @PreAuthorize("@ss.hasPermi('ecom:category:add')")
    @PostMapping
    @ApiOperation("新增分类")
    public AjaxResult add(@Validated @RequestBody Category category) {
        if (!categoryService.insertCategory(category)) {
            return error("新增分类失败");
        }
        return success();
    }

    @PreAuthorize("@ss.hasPermi('ecom:category:edit')")
    @PutMapping
    @ApiOperation("修改分类")
    public AjaxResult edit(@Validated @RequestBody Category category) {
        if (!categoryService.updateCategory(category)) {
            return error("修改分类失败");
        }
        return success();
    }

    @PreAuthorize("@ss.hasPermi('ecom:category:remove')")
    @DeleteMapping(value = "/{categoryId}")
    @ApiOperation("删除分类")
    public AjaxResult remove(@PathVariable Long categoryId) {
        try {
            if (!categoryService.deleteCategoryById(categoryId)) {
                return error("删除分类失败");
            }
            return success();
        } catch (Exception e) {
            log.error("删除分类异常", e);
            return error(e.getMessage());
        }
    }

    @PreAuthorize("@ss.hasPermi('ecom:category:remove')")
    @DeleteMapping
    @ApiOperation("批量删除分类")
    public AjaxResult removeIds(@RequestBody Long[] categoryIds) {
        try {
            if (!categoryService.deleteCategoriesByIds(categoryIds)) {
                return error("批量删除分类失败");
            }
            return success();
        } catch (Exception e) {
            log.error("批量删除分类异常", e);
            return error(e.getMessage());
        }
    }

}
