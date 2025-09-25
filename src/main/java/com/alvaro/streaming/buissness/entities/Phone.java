package com.alvaro.streaming.buissness.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;

@Entity
@Table(name = "phones", uniqueConstraints = @UniqueConstraint(name = "uq_phones_number", columnNames = "number"))
public class Phone {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_phone")
    private Long idPhone;
    private String number;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)      // unidireccional
    @JoinColumn(name = "id_phone_type", nullable = false,
            foreignKey = @ForeignKey(name = "fk_phones_users_type"))
    private PhoneType type;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_phones_clients"))
    @JsonBackReference
    private Client client;

    public Long getId() {
        return idPhone;
    }

    public void setId(Long id) {
        this.idPhone = id;
    }

    public PhoneType getType() {
        return type;
    }

    public void setType(PhoneType type) {
        this.type = type;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Phone)) return false;
        Phone other = (Phone) o;
        return this.getId() != null && this.getId().equals(other.getId());
    }

    @Override
    public int hashCode() {
        return 31; // constante cuando id puede ser null
    }

    @Override
    public String toString() { return "PhoneClient{client=" + client + '}'; }
}
