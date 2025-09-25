package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "nosotros")
public class Nosotros {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_nosotros")
    private Long idNosotros;

    @Column(nullable = false)
    private String description;

    @Column(nullable = false, name = "image_key")
    private String imageKey;
    private Long type;
    private boolean activate;
    @Column(nullable = false)
    private String title;

    public Long getId() {
        return idNosotros;
    }

    public void setId(Long id) {
        this.idNosotros = id;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public boolean isActivo() {
        return activate;
    }

    public void setActivo(boolean activo) {
        this.activate = activo;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }
}
