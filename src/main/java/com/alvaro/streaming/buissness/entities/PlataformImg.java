package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "plataforms_img",
        uniqueConstraints = @UniqueConstraint(name = "uk_plataforms_img_product", columnNames = "product_id"))

public class PlataformImg {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(
            name = "product_id",
            nullable = false,
            unique = true,
            updatable = false,
            foreignKey = @ForeignKey(name = "fk_plataforms_img_product")
    )
    private Product product;
    @Column(nullable = false, length = 512)
    private String image;
    @Column(nullable = false)
    private Integer orden;

    // Activo/inactivo para mostrar o no la slide
    @Column(nullable = false)
    private Boolean activo = true;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Integer getOrden() {
        return orden;
    }

    public void setOrden(Integer orden) {
        this.orden = orden;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }
}
