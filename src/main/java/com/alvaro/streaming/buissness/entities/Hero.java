package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "hero")
public class Hero {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_hero")
    private Long idHero;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(length = 500)
    private String subtitle;

    @Column(name = "redirect_url", length = 500)
    private String redircUrl;

    // Aquí guardamos el path en Supabase Storage, ej: "slides/slide1.jpg"
    @Column(name = "image_key", nullable = false, length = 500)
    private String imageKey;

    // Para ordenar las slides en el carrusel
    @Column(nullable = false)
    private Integer order;

    // Activo/inactivo para mostrar o no la slide
    @Column(nullable = false)
    private Boolean activate = true;

    @Column(nullable = false, name = "image_url_mobile")
    private String imageUrlMobile;

    public Long getId() {
        return idHero;
    }

    public void setId(Long id) {
        this.idHero = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public void setSubtitle(String subtitle) {
        this.subtitle = subtitle;
    }

    public String getCtaUrl() {
        return redircUrl;
    }

    public void setCtaUrl(String ctaUrl) {
        this.redircUrl = ctaUrl;
    }

    public String getImageKey() {
        return imageKey;
    }

    public void setImageKey(String imageKey) {
        this.imageKey = imageKey;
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

    public String getImageUrlMobile() {
        return imageUrlMobile;
    }

    public void setImageUrlMobile(String imageUrlMobile) {
        this.imageUrlMobile = imageUrlMobile;
    }
}
