package com.shop.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.shop.entity.Comment;
import com.shop.entity.User;
import com.shop.mapper.CommentMapper;
import com.shop.mapper.UserMapper;
import com.shop.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private UserMapper userMapper;

    @Override
    public void addComment(Long userId, Long productId, String content) {
        Comment comment = new Comment();
        comment.setUserId(userId);
        comment.setProductId(productId);
        comment.setContent(content);
        comment.setCreateTime(LocalDateTime.now());
        baseMapper.insert(comment);
    }

    @Override
    public List<Comment> listByProductId(Long productId) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getProductId, productId)
               .orderByDesc(Comment::getCreateTime);
        List<Comment> comments = baseMapper.selectList(wrapper);

        // batch-load users (avoid N+1)
        Set<Long> userIds = comments.stream()
                .map(Comment::getUserId).collect(Collectors.toSet());
        if (!userIds.isEmpty()) {
            Map<Long, User> userMap = userMapper.selectBatchIds(userIds)
                    .stream().collect(Collectors.toMap(User::getId, u -> u));
            for (Comment c : comments) {
                User user = userMap.get(c.getUserId());
                if (user != null) {
                    c.setUsername(user.getUsername());
                }
            }
        }
        return comments;
    }
}
