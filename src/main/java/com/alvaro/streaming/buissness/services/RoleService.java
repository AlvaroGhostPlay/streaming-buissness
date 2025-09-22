package com.alvaro.streaming.buissness.services;

import com.alvaro.streaming.buissness.entities.Role;
import com.alvaro.streaming.buissness.entities.api.dto.RoleDto;

import java.util.List;
import java.util.Optional;

public interface RoleService {
    List<Role> findAll();
    Optional<Role> findById(Long id);
    Role save(Role client);
    Optional<Role> deleteById(Long id);
    Optional<Role> update(Long id, Role client);
    Optional<Role> findByRole(String role);
}
