package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.entity.CartItem;
import com.shop.entity.Product;
import com.shop.mapper.CartItemMapper;
import com.shop.mapper.ProductMapper;
import com.shop.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class CartServiceImpl extends ServiceImpl<CartItemMapper, CartItem> implements CartService {

    @Autowired
    private ProductMapper productMapper;

    @Override
    public void add(Long userId, Long productId, Integer quantity) {
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId)
               .eq(CartItem::getProductId, productId);
        CartItem existing = baseMapper.selectOne(wrapper);

        if (existing != null) {
            existing.setQuantity(existing.getQuantity() + quantity);
            baseMapper.updateById(existing);
        } else {
            CartItem item = new CartItem();
            item.setUserId(userId);
            item.setProductId(productId);
            item.setQuantity(quantity);
            baseMapper.insert(item);
        }
    }

    @Override
    public void updateQuantity(Long cartItemId, Integer quantity) {
        CartItem item = baseMapper.selectById(cartItemId);
        if (item != null) {
            item.setQuantity(quantity);
            baseMapper.updateById(item);
        }
    }

    @Override
    public List<CartItem> listByUserId(Long userId) {
        LambdaQueryWrapper<CartItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CartItem::getUserId, userId);
        List<CartItem> items = baseMapper.selectList(wrapper);

        // batch fill product info (avoid N+1)
        Set<Long> productIds = items.stream()
                .map(CartItem::getProductId).collect(Collectors.toSet());
        if (!productIds.isEmpty()) {
            Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                    .stream().collect(Collectors.toMap(Product::getId, p -> p));
            for (CartItem item : items) {
                Product product = productMap.get(item.getProductId());
                if (product != null) {
                    item.setProductName(product.getName());
                    item.setProductPrice(product.getPrice());
                    item.setProductImage(product.getImage());
                    item.setProductStock(product.getStock());
                }
            }
        }
        return items;
    }
}
