package com.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.*;
import com.shop.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private ProductService productService;
    @Autowired
    private OrderService orderService;
    @Autowired
    private CommentService commentService;

    // ======================== 后台首页 ========================
    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("userCount", userService.count());
        model.addAttribute("productCount", productService.count());
        model.addAttribute("orderCount", orderService.count());
        model.addAttribute("commentCount", commentService.count());
        return "admin/index";
    }

    // ======================== 用户管理 ========================
    @GetMapping("/user")
    public String userList(@RequestParam(defaultValue = "1") Integer pageNum,
                           @RequestParam(defaultValue = "10") Integer pageSize,
                           Model model) {
        IPage<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(User::getCreateTime);
        IPage<User> result = userService.page(page, wrapper);
        model.addAttribute("page", result);
        return "admin/user-list";
    }

    @GetMapping("/user/delete")
    public String deleteUser(@RequestParam Long id) {
        userService.removeById(id);
        return "redirect:/admin/user";
    }

    // ======================== 分类管理 ========================
    @GetMapping("/category")
    public String categoryList(Model model) {
        model.addAttribute("categories", categoryService.list());
        return "admin/category-list";
    }

    @PostMapping("/category/save")
    public String saveCategory(Category category) {
        categoryService.saveOrUpdate(category);
        return "redirect:/admin/category";
    }

    @GetMapping("/category/delete")
    public String deleteCategory(@RequestParam Long id, Model model) {
        long count = productService.count(
                new LambdaQueryWrapper<Product>().eq(Product::getCategoryId, id));
        if (count > 0) {
            model.addAttribute("categories", categoryService.list());
            model.addAttribute("error", "该分类下有 " + count + " 个商品，无法删除");
            return "admin/category-list";
        }
        categoryService.removeById(id);
        return "redirect:/admin/category";
    }

    // ======================== 商品管理 ========================
    @GetMapping("/product")
    public String productList(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              Model model) {
        IPage<Product> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Product::getCreateTime);
        IPage<Product> result = productService.page(page, wrapper);

        // build category map for O(1) lookup
        List<Category> categories = categoryService.list();
        Map<Long, String> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        for (Product p : result.getRecords()) {
            p.setCategoryName(categoryMap.getOrDefault(p.getCategoryId(), ""));
        }

        model.addAttribute("page", result);
        model.addAttribute("categories", categories);
        return "admin/product-list";
    }

    @GetMapping("/product/edit")
    public String editProduct(@RequestParam(required = false) Long id, Model model) {
        Product product = id != null ? productService.getById(id) : new Product();
        List<Category> categories = categoryService.list();
        model.addAttribute("product", product);
        model.addAttribute("categories", categories);
        return "admin/product-edit";
    }

    @PostMapping("/product/save")
    public String saveProduct(Product product, Model model) {
        if (product.getName() == null || product.getName().trim().isEmpty()) {
            model.addAttribute("error", "商品名称不能为空");
            return prepareEditView(product, model);
        }
        if (product.getPrice() == null || product.getPrice().compareTo(java.math.BigDecimal.ZERO) < 0) {
            model.addAttribute("error", "商品价格不能为负数");
            return prepareEditView(product, model);
        }
        if (product.getStock() == null || product.getStock() < 0) {
            model.addAttribute("error", "商品库存不能为负数");
            return prepareEditView(product, model);
        }
        productService.saveOrUpdate(product);
        return "redirect:/admin/product";
    }

    private String prepareEditView(Product product, Model model) {
        List<Category> categories = categoryService.list();
        model.addAttribute("product", product);
        model.addAttribute("categories", categories);
        return "admin/product-edit";
    }

    @GetMapping("/product/delete")
    public String deleteProduct(@RequestParam Long id) {
        productService.removeById(id);
        return "redirect:/admin/product";
    }

    // ======================== 订单管理 ========================
    @GetMapping("/order")
    public String orderList(@RequestParam(defaultValue = "1") Integer pageNum,
                            @RequestParam(defaultValue = "10") Integer pageSize,
                            Model model) {
        IPage<Order> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Order::getCreateTime);
        IPage<Order> result = orderService.page(page, wrapper);

        // batch fill username (avoid N+1)
        Set<Long> userIds = result.getRecords().stream()
                .map(Order::getUserId).collect(Collectors.toSet());
        if (!userIds.isEmpty()) {
            Map<Long, User> userMap = userService.listByIds(userIds)
                    .stream().collect(Collectors.toMap(User::getId, u -> u));
            for (Order o : result.getRecords()) {
                User u = userMap.get(o.getUserId());
                if (u != null) o.setUsername(u.getUsername());
            }
        }

        model.addAttribute("page", result);
        return "admin/order-list";
    }

    @GetMapping("/order/detail")
    public String orderDetail(@RequestParam Long id, Model model) {
        Order order = orderService.getDetail(id);
        User user = userService.getById(order.getUserId());
        if (user != null) order.setUsername(user.getUsername());
        model.addAttribute("order", order);
        return "admin/order-detail";
    }

    @GetMapping("/order/status")
    public String updateOrderStatus(@RequestParam Long id, @RequestParam Integer status) {
        Order order = orderService.getById(id);
        if (order != null) {
            order.setStatus(status);
            orderService.updateById(order);
        }
        return "redirect:/admin/order";
    }

    // ======================== 评论管理 ========================
    @GetMapping("/comment")
    public String commentList(@RequestParam(defaultValue = "1") Integer pageNum,
                              @RequestParam(defaultValue = "10") Integer pageSize,
                              Model model) {
        IPage<Comment> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Comment::getCreateTime);
        IPage<Comment> result = commentService.page(page, wrapper);

        // batch fill username (avoid N+1)
        Set<Long> userIds = result.getRecords().stream()
                .map(Comment::getUserId).collect(Collectors.toSet());
        if (!userIds.isEmpty()) {
            Map<Long, User> userMap = userService.listByIds(userIds)
                    .stream().collect(Collectors.toMap(User::getId, u -> u));
            for (Comment c : result.getRecords()) {
                User u = userMap.get(c.getUserId());
                if (u != null) c.setUsername(u.getUsername());
            }
        }

        model.addAttribute("page", result);
        return "admin/comment-list";
    }

    @GetMapping("/comment/delete")
    public String deleteComment(@RequestParam Long id) {
        commentService.removeById(id);
        return "redirect:/admin/comment";
    }
}
