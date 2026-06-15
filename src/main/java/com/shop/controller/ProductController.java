package com.shop.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shop.entity.Category;
import com.shop.entity.Comment;
import com.shop.entity.Product;
import com.shop.service.CategoryService;
import com.shop.service.CommentService;
import com.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;
    @Autowired
    private CategoryService categoryService;
    @Autowired
    private CommentService commentService;

    @GetMapping("/list")
    public String list(@RequestParam(defaultValue = "1") Integer pageNum,
                       @RequestParam(defaultValue = "12") Integer pageSize,
                       @RequestParam(required = false) Long categoryId,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String productionPlace,
                       Model model) {
        IPage<Product> page = new Page<>(pageNum, pageSize);
        IPage<Product> result = productService.search(page, categoryId, keyword, productionPlace);

        // build category map for O(1) lookup
        List<Category> categories = categoryService.list();
        Map<Long, String> categoryMap = categories.stream()
                .collect(Collectors.toMap(Category::getId, Category::getName));
        for (Product p : result.getRecords()) {
            p.setCategoryName(categoryMap.getOrDefault(p.getCategoryId(), ""));
        }

        model.addAttribute("page", result);
        model.addAttribute("categories", categories);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("keyword", keyword);
        model.addAttribute("productionPlace", productionPlace);
        return "product/list";
    }

    @GetMapping("/detail")
    public String detail(@RequestParam Long id, Model model) {
        Product product = productService.getById(id);
        if (product == null) {
            return "redirect:/product/list";
        }

        Category category = categoryService.getById(product.getCategoryId());
        product.setCategoryName(category != null ? category.getName() : "");

        List<Comment> comments = commentService.listByProductId(id);
        List<Category> categories = categoryService.list();

        model.addAttribute("product", product);
        model.addAttribute("comments", comments);
        model.addAttribute("categories", categories);
        return "product/detail";
    }
}
