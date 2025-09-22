package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "clients_products",
uniqueConstraints = @UniqueConstraint(name = "uq_client_product", columnNames = {"client_id", "product_id"}))
public class ClientProduct {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_cp_client"))
    private Client client;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, foreignKey = @ForeignKey(name = "fk_cp_product"))
    private Product product;

    @Column(nullable = false)
    private LocalDate renewedAt;

    @Column(nullable = false)
    private LocalDate expiresAt;


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public LocalDate getRenewedAt() {
        return renewedAt;
    }

    public void setRenewedAt(LocalDate renewedAt) {
        this.renewedAt = renewedAt;
    }

    public LocalDate getExpiresAt() {
        return expiresAt;
    }

    public void setExpiresAt(LocalDate expiresAt) {
        this.expiresAt = expiresAt;
    }
}
