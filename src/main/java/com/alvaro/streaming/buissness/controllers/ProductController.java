package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.entities.api.dto.ProductDtoReq;
import com.alvaro.streaming.buissness.services.ProductServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin("*")
public class ProductController {

    @Autowired
    ProductServiceImpl productService;

    @GetMapping("/products-clients")
    public ResponseEntity<?> getClientProducts() {
        return ResponseEntity.ok(productService.findProductAndClient());
    }

    @GetMapping("/product-client")
    public ResponseEntity<?> getClientProduct(@RequestParam Long clientId, @RequestParam Long productId) {
        return ResponseEntity.ok().body(productService.findProductAndClientById(clientId, productId));
    }

    @GetMapping("/products")
    public ResponseEntity<?> getAllProducts() {
        return ResponseEntity.ok().body(productService.getAllProducts());
    }

    @PostMapping("/product")
    public ResponseEntity<?> saveProduct(@RequestBody ProductDtoReq productDtoReq) {
        return ResponseEntity.ok().body(productService.create(productDtoReq));
    }

    @PutMapping("/product")
    public ResponseEntity<?> updateProduct(@RequestBody ProductDtoReq productDtoReq) {
        return ResponseEntity.ok().body(productService.update(productDtoReq));
    }

    @DeleteMapping("product/{id}")
    public ResponseEntity<?> deleteProduct(@PathVariable Long id ) {
        return  ResponseEntity.ok().body(productService.remove(id));
    }
}
