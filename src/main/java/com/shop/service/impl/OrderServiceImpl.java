package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.entity.*;
import com.shop.mapper.*;
import com.shop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    @Autowired
    private CartItemMapper cartItemMapper;
    @Autowired
    private ProductMapper productMapper;
    @Autowired
    private OrderItemMapper orderItemMapper;
    @Autowired
    private UserMapper userMapper;

    @Override
    @Transactional
    public Order createOrder(Long userId, String receiverName, String receiverPhone, String receiverAddress) {
        // get cart items
        LambdaQueryWrapper<CartItem> cartWrapper = new LambdaQueryWrapper<>();
        cartWrapper.eq(CartItem::getUserId, userId);
        List<CartItem> cartItems = cartItemMapper.selectList(cartWrapper);

        if (cartItems.isEmpty()) {
            return null;
        }

        // batch-load all products once
        Set<Long> productIds = cartItems.stream()
                .map(CartItem::getProductId).collect(Collectors.toSet());
        Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                .stream().collect(Collectors.toMap(Product::getId, p -> p));

        // calculate total and check stock
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cartItems) {
            Product p = productMap.get(ci.getProductId());
            if (p == null || p.getStock() < ci.getQuantity()) {
                throw new RuntimeException("商品 " + (p != null ? p.getName() : "未知") + " 库存不足");
            }
            total = total.add(p.getPrice().multiply(BigDecimal.valueOf(ci.getQuantity())));
        }

        // create order
        Order order = new Order();
        order.setOrderNo(generateOrderNo());
        order.setUserId(userId);
        order.setTotalAmount(total);
        order.setStatus(0);
        order.setReceiverName(receiverName);
        order.setReceiverPhone(receiverPhone);
        order.setReceiverAddress(receiverAddress);
        order.setCreateTime(LocalDateTime.now());
        baseMapper.insert(order);

        // create order items & reduce stock (reuse product map)
        for (CartItem ci : cartItems) {
            Product p = productMap.get(ci.getProductId());

            OrderItem oi = new OrderItem();
            oi.setOrderId(order.getId());
            oi.setProductId(p.getId());
            oi.setProductName(p.getName());
            oi.setPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            orderItemMapper.insert(oi);

            // reduce stock
            p.setStock(p.getStock() - ci.getQuantity());
            productMapper.updateById(p);
        }

        // clear cart
        cartItemMapper.delete(cartWrapper);

        return order;
    }

    @Override
    public void cancelOrder(Long orderId, Long userId) {
        Order order = baseMapper.selectById(orderId);
        if (order != null && order.getUserId().equals(userId) && order.getStatus() == 0) {
            order.setStatus(4);
            baseMapper.updateById(order);

            // restore stock (batch load products)
            LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(OrderItem::getOrderId, orderId);
            List<OrderItem> items = orderItemMapper.selectList(wrapper);
            if (!items.isEmpty()) {
                Set<Long> productIds = items.stream()
                        .map(OrderItem::getProductId).collect(Collectors.toSet());
                Map<Long, Product> productMap = productMapper.selectBatchIds(productIds)
                        .stream().collect(Collectors.toMap(Product::getId, p -> p));
                for (OrderItem oi : items) {
                    Product p = productMap.get(oi.getProductId());
                    if (p != null) {
                        p.setStock(p.getStock() + oi.getQuantity());
                        productMapper.updateById(p);
                    }
                }
            }
        }
    }

    @Override
    public IPage<Order> listByUserId(IPage<Order> page, Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
               .orderByDesc(Order::getCreateTime);
        IPage<Order> result = baseMapper.selectPage(page, wrapper);

        // batch-load order items for all orders on this page
        List<Long> orderIds = result.getRecords().stream()
                .map(Order::getId).collect(Collectors.toList());
        if (!orderIds.isEmpty()) {
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.in(OrderItem::getOrderId, orderIds);
            List<OrderItem> allItems = orderItemMapper.selectList(itemWrapper);
            Map<Long, List<OrderItem>> itemMap = new HashMap<>();
            for (OrderItem oi : allItems) {
                itemMap.computeIfAbsent(oi.getOrderId(), k -> new ArrayList<>()).add(oi);
            }
            for (Order order : result.getRecords()) {
                order.setItems(itemMap.getOrDefault(order.getId(), Collections.emptyList()));
            }
        }
        return result;
    }

    @Override
    public Order getDetail(Long orderId) {
        Order order = baseMapper.selectById(orderId);
        if (order != null) {
            fillOrderItems(order);
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                order.setUsername(user.getUsername());
            }
        }
        return order;
    }

    private void fillOrderItems(Order order) {
        LambdaQueryWrapper<OrderItem> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(OrderItem::getOrderId, order.getId());
        order.setItems(orderItemMapper.selectList(wrapper));
    }

    private String generateOrderNo() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().replace("-", "").substring(0, 6);
    }
}
