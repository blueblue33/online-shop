package com.shop.controller;

import com.shop.entity.User;
import com.shop.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpSession;

@Controller
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/comment/add")
    public String add(@RequestParam Long productId,
                      @RequestParam String content,
                      HttpSession session, Model model) {
        User user = (User) session.getAttribute("user");
        if (content == null || content.trim().isEmpty()) {
            model.addAttribute("error", "评论内容不能为空");
            return "redirect:/product/detail?id=" + productId;
        }
        commentService.addComment(user.getId(), productId, content.trim());
        return "redirect:/product/detail?id=" + productId;
    }
}
