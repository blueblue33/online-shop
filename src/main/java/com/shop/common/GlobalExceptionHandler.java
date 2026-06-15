package com.shop.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(DataAccessException.class)
    public String handleDataAccessException(DataAccessException e, Model model) {
        log.error("数据库异常", e);
        model.addAttribute("result", Result.error("数据库操作异常，请稍后重试"));
        return "error";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException e, Model model) {
        log.warn("参数异常: {}", e.getMessage());
        model.addAttribute("result", Result.error(e.getMessage()));
        return "error";
    }

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException e, Model model) {
        log.error("运行时异常", e);
        model.addAttribute("result", Result.error(
                e.getMessage() != null ? e.getMessage() : "系统繁忙，请稍后重试"));
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public String handleException(Exception e, Model model) {
        log.error("系统异常", e);
        model.addAttribute("result", Result.error("系统繁忙，请稍后重试"));
        return "error";
    }
}
