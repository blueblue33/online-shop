package com.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.Order;
import com.shop.entity.User;
import com.shop.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/confirm")
    public String confirm(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        model.addAttribute("user", user);
        return "order/confirm";
    }

    @PostMapping("/submit")
    public String submit(@RequestParam String receiverName,
                         @RequestParam String receiverPhone,
                         @RequestParam String receiverAddress,
                         HttpSession session,
                         Model model) {
        User user = (User) session.getAttribute("user");

        // validation
        if (receiverName == null || receiverName.trim().isEmpty()) {
            model.addAttribute("error", "收货人姓名不能为空");
            model.addAttribute("user", user);
            return "order/confirm";
        }
        if (receiverPhone == null || receiverPhone.trim().isEmpty()) {
            model.addAttribute("error", "收货人电话不能为空");
            model.addAttribute("user", user);
            return "order/confirm";
        }
        if (receiverAddress == null || receiverAddress.trim().isEmpty()) {
            model.addAttribute("error", "收货地址不能为空");
            model.addAttribute("user", user);
            return "order/confirm";
        }

        try {
            Order order = orderService.createOrder(user.getId(), receiverName, receiverPhone, receiverAddress);
            if (order == null) {
                model.addAttribute("error", "购物车为空");
                model.addAttribute("user", user);
                return "order/confirm";
            }
            return "redirect:/order/list";
        } catch (RuntimeException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("user", user);
            return "order/confirm";
        }
    }

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "10") Integer pageSize,
                       HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        IPage<Order> page = new Page<>(pageNum, pageSize);
        IPage<Order> result = orderService.listByUserId(page, user.getId());
        model.addAttribute("page", result);
        return "order/list";
    }

    @GetMapping("/detail")
    public String detail(@RequestParam Long orderId, Model model) {
        Order order = orderService.getDetail(orderId);
        model.addAttribute("order", order);
        return "order/detail";
    }

    @GetMapping("/cancel")
    public String cancel(@RequestParam Long orderId, HttpSession session) {
        User user = (User) session.getAttribute("user");
        orderService.cancelOrder(orderId, user.getId());
        return "redirect:/order/list";
    }
}
