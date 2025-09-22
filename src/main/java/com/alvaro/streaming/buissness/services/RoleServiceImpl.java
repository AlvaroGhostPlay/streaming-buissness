package com.alvaro.streaming.buissness.services;

import com.alvaro.streaming.buissness.entities.Role;
import com.alvaro.streaming.buissness.entities.api.dto.RoleDto;
import com.alvaro.streaming.buissness.entities.api.mapper.RoleMapper;
import com.alvaro.streaming.buissness.repositories.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class RoleServiceImpl implements RoleService {

    @Autowired
    RoleRepository roleRepository;

    @Autowired
    RoleMapper roleMapper;

    @Override
    public List<Role> findAll() {
        return roleRepository.findAll();
    }

    @Override
    public Optional<Role> findById(Long id) {
        return Optional.empty();
    }

    @Override
    public Role save(Role client) {
        return null;
    }

    @Override
    public Optional<Role> deleteById(Long id) {
        return Optional.empty();
    }

    @Override
    public Optional<Role> update(Long id, Role client) {
        return Optional.empty();
    }

    @Override
    public Optional<Role> findByRole(String role) {
        return roleRepository.findByName(role);
    }
}
