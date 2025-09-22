package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.PhoneType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface PhoneTypeRepository extends JpaRepository<PhoneType, Long> {
    Optional<PhoneType> findByName(String name);
    Optional<PhoneType> findByCode(String code);

}
