package com.alvaro.streaming.buissness.entities;

import jakarta.persistence.*;

@Entity
@Table(name = "phone_types", uniqueConstraints = @UniqueConstraint(name="uq_phone_type_code", columnNames = "code"))
public class PhoneType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_phone_type")
    private Long idPhoneType;
    private String name;
    private String code;

    public Long getId() {
        return idPhoneType;
    }

    public void setId(Long id) {
        this.idPhoneType = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    @Override public boolean equals(Object o){ if(this==o) return true; if(!(o instanceof PhoneType other)) return false; return idPhoneType!=null && idPhoneType.equals(other.idPhoneType); }
    @Override public int hashCode(){ return 31; }
}
