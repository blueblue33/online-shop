package com.shop.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.entity.Comment;

import java.util.List;

public interface CommentService extends IService<Comment> {

    void addComment(Long userId, Long productId, String content);

    List<Comment> listByProductId(Long productId);
}
