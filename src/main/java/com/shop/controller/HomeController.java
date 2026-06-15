package com.shop.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.shop.entity.Category;
import com.shop.entity.Product;
import com.shop.service.CategoryService;
import com.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class HomeController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;

    @GetMapping("/")
    public String index(Model model) {
        // hot products (top 8)
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getIsHot, 1)
               .orderByDesc(Product::getCreateTime)
               .last("LIMIT 8");
        List<Product> hotProducts = productService.list(wrapper);

        // all categories
        List<Category> categories = categoryService.list();

        model.addAttribute("hotProducts", hotProducts);
        model.addAttribute("categories", categories);
        return "index";
    }
}
