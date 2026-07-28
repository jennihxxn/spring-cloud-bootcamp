package com.njone.catalogservice.controller;

import com.njone.catalogservice.model.Product;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
public class CatalogController {

    private final List<Product> products = List.of(
            new Product("p1", "Mechanical Keyboard", 89000),
            new Product("p2", "Wireless Mouse", 35000),
            new Product("p3", "27-inch Monitor", 320000)
    );

    // 상품 목록
    @GetMapping
    public List<Product> list() {
        return products;
    }
}
