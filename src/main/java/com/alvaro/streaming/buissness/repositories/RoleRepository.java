package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.Role;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findByName(String role);           // p.ej. "USER", "ADMIN"
    List<Role> findByNameIn(Collection<String> roles);

    @EntityGraph
    Optional<Role> findById(Long id);


    //@EntityGraph
    //List<Role> findAll();

}
