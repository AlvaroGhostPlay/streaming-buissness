package com.alvaro.streaming.buissness.entities.api.mapper;

import com.alvaro.streaming.buissness.entities.Role;
import com.alvaro.streaming.buissness.entities.api.dto.RoleDto;
import org.springframework.stereotype.Service;


@Service
public class RoleMapper {
    public RoleDto toDto(Role role) {
        RoleDto roleDto = new RoleDto(role.getId(), role.getRole());
        return roleDto;
    }
}
