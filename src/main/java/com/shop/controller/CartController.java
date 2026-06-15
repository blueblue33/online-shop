package com.shop.controller;

import com.shop.entity.CartItem;
import com.shop.entity.Product;
import com.shop.entity.User;
import com.shop.service.CartService;
import com.shop.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;
import java.util.List;

@Controller
@RequestMapping("/cart")
public class CartController {

    @Autowired
    private CartService cartService;
    @Autowired
    private ProductService productService;

    @PostMapping("/add")
    public String add(@RequestParam Long productId,
                      @RequestParam(defaultValue = "1") Integer quantity,
                      HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        Product product = productService.getById(productId);
        if (product == null || product.getStock() < quantity) {
            model.addAttribute("error", "商品库存不足或不存在");
            return "redirect:/product/detail?id=" + productId;
        }
        cartService.add(user.getId(), productId, quantity);
        return "redirect:/cart/list";
    }

    @GetMapping("/list")
    public String list(HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        List<CartItem> items = cartService.listByUserId(user.getId());
        model.addAttribute("items", items);
        return "cart/list";
    }

    @PostMapping("/update")
    public String update(@RequestParam Long cartItemId, @RequestParam Integer quantity,
                         HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        CartItem cartItem = cartService.getById(cartItemId);
        if (cartItem == null || !cartItem.getUserId().equals(user.getId())) {
            model.addAttribute("error", "操作无效");
            List<CartItem> items = cartService.listByUserId(user.getId());
            model.addAttribute("items", items);
            return "cart/list";
        }
        if (quantity <= 0) {
            cartService.removeById(cartItemId);
        } else {
            cartService.updateQuantity(cartItemId, quantity);
        }
        return "redirect:/cart/list";
    }

    @GetMapping("/delete")
    public String delete(@RequestParam Long cartItemId, HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        CartItem cartItem = cartService.getById(cartItemId);
        if (cartItem == null || !cartItem.getUserId().equals(user.getId())) {
            model.addAttribute("error", "操作无效");
            List<CartItem> items = cartService.listByUserId(user.getId());
            model.addAttribute("items", items);
            return "cart/list";
        }
        cartService.removeById(cartItemId);
        return "redirect:/cart/list";
    }
}
