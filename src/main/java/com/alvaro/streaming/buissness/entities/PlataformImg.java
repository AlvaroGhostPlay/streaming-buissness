package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "plataforms_img",
        uniqueConstraints = @UniqueConstraint(name = "uk_plataforms_img_product", columnNames = "product_id"))

public class PlataformImg {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_plataforms_img")
    private Long idPlataformsImg;
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "product_id",
            nullable = false,
            unique = true,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_plataforms_img_product")
    )
    private Product product;
    @Column(nullable = false, length = 512, name = "image_key")
    private String imageKey;
    @Column(nullable = false)
    private Integer order;

    // Activo/inactivo para mostrar o no la slide
    @Column(nullable = false)
    private Boolean activate = true;

    public Long getId() {
        return idPlataformsImg;
    }

    public void setId(Long id) {
        this.idPlataformsImg = id;
    }

    public String getImage() {
        return imageKey;
    }

    public void setImage(String image) {
        this.imageKey = image;
    }

    public Integer getOrden() {
        return order;
    }

    public void setOrden(Integer orden) {
        this.order = orden;
    }

    public Boolean getActivo() {
        return activate;
    }

    public void setActivo(Boolean activo) {
        this.activate = activo;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
