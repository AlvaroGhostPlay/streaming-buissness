package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_product")
    private Long idProduct;
    @Column(name = "product_name")
    private String productName;
    private Double price;

    public Long getId() {
        return idProduct;
    }

    public void setId(Long id) {
        this.idProduct = id;
    }

    public String getProducName() {
        return productName;
    }

    public void setProducName(String producName) {
        this.productName = producName;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }
}
