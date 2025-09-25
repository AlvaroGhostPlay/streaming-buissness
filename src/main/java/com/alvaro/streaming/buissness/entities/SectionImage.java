package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "section_images")
public class SectionImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_section_image")
    private Long idSectionImage;
    @Column(nullable = false, name = "image_key")
    private String imageKey;

    @Column(nullable = false)
    private Long type;

    @Column(nullable = false)
    private boolean activate;

    public Long getId() {
        return idSectionImage;
    }

    public void setId(Long id) {
        this.idSectionImage = id;
    }

    public String getImageUrl() {
        return imageKey;
    }

    public void setImageUrl(String imageUrl) {
        this.imageKey = imageUrl;
    }

    public Long getTipo() {
        return type;
    }

    public void setTipo(Long tipo) {
        this.type = tipo;
    }

    public boolean isActive() {
        return activate;
    }

    public void setActive(boolean active) {
        this.activate = active;
    }
}
