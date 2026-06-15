package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.entity.Product;
import com.shop.mapper.ProductMapper;
import com.shop.service.ProductService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Service
public class ProductServiceImpl extends ServiceImpl<ProductMapper, Product> implements ProductService {

    @Override
    public IPage<Product> search(IPage<Product> page, Long categoryId, String keyword, String productionPlace) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(keyword), Product::getName, keyword);
        wrapper.eq(categoryId != null, Product::getCategoryId, categoryId);
        wrapper.like(StringUtils.hasText(productionPlace), Product::getProductionPlace, productionPlace);
        wrapper.orderByDesc(Product::getCreateTime);
        return baseMapper.selectPage(page, wrapper);
    }
}
