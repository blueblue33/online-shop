package com.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.entity.CartItem;

import java.util.List;

public interface CartService extends IService<CartItem> {

    void add(Long userId, Long productId, Integer quantity);

    void updateQuantity(Long cartItemId, Integer quantity);

    List<CartItem> listByUserId(Long userId);
}
