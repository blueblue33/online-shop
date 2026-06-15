package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.entity.Order;

public interface OrderService extends IService<Order> {

    Order createOrder(Long userId, String receiverName, String receiverPhone, String receiverAddress);

    void cancelOrder(Long orderId, Long userId);

    IPage<Order> listByUserId(IPage<Order> page, Long userId);

    Order getDetail(Long orderId);
}
