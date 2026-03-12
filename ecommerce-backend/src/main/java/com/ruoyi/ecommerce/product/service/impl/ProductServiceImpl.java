package com.ruoyi.ecommerce.product.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ruoyi.common.core.exception.ServiceException;
import com.ruoyi.ecommerce.product.entity.Product;
import com.ruoyi.ecommerce.product.mapper.ProductMapper;
import com.ruoyi.ecommerce.product.service.ProductService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 商品服务实现类
 * 
 * @author ruoyi
 */
@Slf4j
@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public Page<Product> selectProductPage(int pageNum, int pageSize, String productName, Long categoryId, Integer status) {
        Page<Product> page = new Page<>(pageNum, pageSize);

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        // 商品名称模糊查询
        if (productName != null && !productName.trim().isEmpty()) {
            wrapper.like(Product::getTitle, productName.trim());
        }

        // 分类 ID 筛选
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }

        // 状态筛选
        if (status != null) {
            wrapper.eq(Product::getStatus, status);
        }

        // 排序：按创建时间倒序
        wrapper.orderByDesc(Product::getCreatedTime);

        return page(page, wrapper);
    }

    @Override
    public Product selectProductDetail(Long productId) {
        Product product = productMapper.selectProductDetail(productId);
        if (product == null) {
            throw new ServiceException("商品不存在");
        }
        return product;
    }

    @Override
    public List<Product> selectProductsByCategory(Long categoryId) {
        return productMapper.selectProductsByCategory(categoryId);
    }

    @Override
    public List<Product> selectSalesRanking(Integer limit) {
        return productMapper.selectSalesRanking(limit != null ? limit : 10);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean insertProduct(Product product) {
        // 检查分类是否存在
        if (product.getCategoryId() == null) {
            throw new ServiceException("请选择分类");
        }

        // 检查必填字段
        if (product.getTitle() == null || product.getTitle().trim().isEmpty()) {
            throw new ServiceException("商品标题不能为空");
        }

        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("商品价格必须大于 0");
        }

        // 设置创建人信息
        product.setCreateBy("admin");
        product.setCreateTime(null);

        // 默认状态：未上架
        if (product.getStatus() == null) {
            product.setStatus(0);
        }

        return baseMapper.insert(product) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateProduct(Product product) {
        Product oldProduct = baseMapper.selectById(product.getProductId());
        if (oldProduct == null) {
            throw new ServiceException("商品不存在");
        }

        // 检查必填字段
        if (product.getTitle() == null || product.getTitle().trim().isEmpty()) {
            throw new ServiceException("商品标题不能为空");
        }

        if (product.getPrice() == null || product.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ServiceException("商品价格必须大于 0");
        }

        // 上架的商品必须有库存
        if (product.getStatus() == 1 && product.getStock() != null && product.getStock() <= 0) {
            throw new ServiceException("上架商品必须有库存");
        }

        // 如果修改了分类，检查新分类是否存在
        if (product.getCategoryId() != null && !product.getCategoryId().equals(oldProduct.getCategoryId())) {
            // 这里可以添加分类存在性检查
        }

        product.setUpdateTime(null);
        product.setUpdateBy("admin");

        return baseMapper.updateById(product) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProductById(Long productId) {
        Product product = baseMapper.selectById(productId);
        if (product == null) {
            throw new ServiceException("商品不存在");
        }

        // 已上架的商品不允许删除
        if (product.getStatus() == 1) {
            throw new ServiceException("已上架的商品不允许删除，请先下架");
        }

        return baseMapper.deleteById(productId) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteProductsByIds(Long[] productIds) {
        if (CollUtil.isEmpty(productIds)) {
            throw new ServiceException("请选择要删除的商品");
        }

        for (Long productId : productIds) {
            deleteProductById(productId);
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean onShelf(Long productId) {
        Product product = baseMapper.selectById(productId);
        if (product == null) {
            throw new ServiceException("商品不存在");
        }

        if (product.getStatus() == 1) {
            throw new ServiceException("商品已上架");
        }

        // 上架必须有库存
        if (product.getStock() == null || product.getStock() <= 0) {
            throw new ServiceException("上架商品必须有库存");
        }

        product.setStatus(1);
        product.setUpdateTime(null);
        product.setUpdateBy("admin");

        return baseMapper.updateById(product) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean offShelf(Long productId) {
        Product product = baseMapper.selectById(productId);
        if (product == null) {
            throw new ServiceException("商品不存在");
        }

        if (product.getStatus() == 2) {
            throw new ServiceException("商品已下架");
        }

        product.setStatus(2);
        product.setUpdateTime(null);
        product.setUpdateBy("admin");

        return baseMapper.updateById(product) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateSales(Long productId, Integer quantity) {
        if (quantity == null || quantity <= 0) {
            throw new ServiceException("销售数量必须大于 0");
        }

        int rows = productMapper.updateSales(productId, quantity);
        return rows > 0;
    }

    @Override
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return new ArrayList<>();
        }

        return baseMapper.selectList(new LambdaQueryWrapper<Product>()
                .like(Product::getTitle, keyword.trim())
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales));
    }

    @Override
    public Product getProductBySkuId(Long skuId) {
        return productMapper.selectProductBySkuId(skuId);
    }

}
