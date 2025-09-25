package com.alvaro.streaming.buissness.entities;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_user")
    private Long idUser;

    private String username;
    private String password;

    @Column(name = "pass_tmp_time")
    private LocalDate passwordTemporalExpiryDate;
    @Column(name = "pass_create")
    private LocalDate passwordCreatedDate;
    @Column(name = "pass_update")
    private LocalDate passwordModifiedDate;
    @Column(name = "need_chg_pass")
    private Boolean needChgPass;

    //@JsonBackReference
    //hacer esto para cuando no este la tabla intermedia y sea de muchos a muchos
    @JsonIgnoreProperties({"users", "handler", "hibernateLazyInitializer"})
    @ManyToMany
    @JoinTable(
            name = "users_roles",
            joinColumns = @JoinColumn(name = "user_id", foreignKey = @ForeignKey(name = "fk_users_roles_user")),
            inverseJoinColumns = @JoinColumn(name = "role_id", foreignKey = @ForeignKey(name = "fk_users_roles_role")),
            uniqueConstraints = @UniqueConstraint(columnNames = {"user_id", "role_id"}) // OJO: dos columnas separadas
    )
    private Set<Role> roles;

    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval=true)
    @JoinColumn(name = "client_id", nullable = false, unique = true,
            foreignKey = @ForeignKey(name = "fk_c_client_id"))
    private Client client;



    public User() {
        roles = new HashSet<>();
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDate getPasswordCreatedDate() {
        return passwordCreatedDate;
    }

    public void setPasswordCreatedDate(LocalDate passwordCreatedDate) {
        this.passwordCreatedDate = passwordCreatedDate;
    }

    public LocalDate getPasswordTemporalExpiryDate() {
        return passwordTemporalExpiryDate;
    }

    public void setPasswordTemporalExpiryDate(LocalDate passwordTemporalExpiryDate) {
        this.passwordTemporalExpiryDate = passwordTemporalExpiryDate;
    }

    public LocalDate getPasswordModifiedDate() {
        return passwordModifiedDate;
    }

    public void setPasswordModifiedDate(LocalDate passwordModifiedDate) {
        this.passwordModifiedDate = passwordModifiedDate;
    }

    public Long getId() {
        return idUser;
    }

    public void setId(Long id) {
        this.idUser = id;
    }

    public Client getClient() {
        return client;
    }

    public void setClient(Client client) {
        this.client = client;
    }

    public Boolean isNeedChgPass() {
        return needChgPass;
    }

    public void setNeedChgPass(Boolean needChgPass) {
        this.needChgPass = needChgPass;
    }

    public void addRoles(Set<Role> roles) {
        this.roles.clear();
        for (Role role : roles) {
            if (role == null) return;
            if (!this.roles.contains(role)) this.roles.add(role);
          //  if (role.getUsers() != this) role.setUsers(new HashSet<User>().add());
        }
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User user)) return false;
        return Objects.equals(getId(), user.getId()) && Objects.equals(username, user.username);
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), username);
    }
}
