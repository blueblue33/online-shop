package com.shop.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.shop.entity.Product;

public interface ProductService extends IService<Product> {

    IPage<Product> search(IPage<Product> page, Long categoryId, String keyword, String productionPlace);
}
