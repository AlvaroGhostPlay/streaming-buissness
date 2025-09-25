package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@ToString(exclude = "phones")
@Entity
@Table(name="clients")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_client")
    private Long idClient;
    private String name;
    private String lastname;
    private String email;

    @OneToMany(mappedBy = "client", cascade = CascadeType.ALL, orphanRemoval = true)
    //@JsonBackReference
    private List<Phone> phones = new ArrayList<Phone>();

    @OneToOne(mappedBy = "client", fetch = FetchType.LAZY)
    private User user;



    public List<Phone> getPhones() {
        return phones;
    }

    public void setPhones(List<Phone> phone) {
        this.phones.clear();                  // ✅ modifica la colección gestionada
        if (phone != null) {
            for (Phone p : phone) addPhone(p); // asegura ambos lados
        }
    }

    public Long getId() {
        return idClient;
    }

    public void setId(Long id) {
        this.idClient = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastname() {
        return lastname;
    }

    public void setLastname(String lastname) {
        this.lastname = lastname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }




    public void addPhone(Phone phone) {
        if (phone == null) return;
        if (!this.phones.contains(phone)) {
            this.phones.add(phone);
        }
        if (phone.getClient() != this) {
            phone.setClient(this);
        }
    }
}
