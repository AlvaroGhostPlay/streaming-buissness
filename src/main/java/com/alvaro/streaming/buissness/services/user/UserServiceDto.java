package com.alvaro.streaming.buissness.services.user;

import com.alvaro.streaming.buissness.entities.api.dto.UserCreateReq;
import com.alvaro.streaming.buissness.entities.api.dto.UserDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface UserServiceDto {
        List<UserDto> findAll();
        UserDto findById(Long id);
        UserDto save(UserCreateReq client);
        UserDto deleteById(Long id);
        UserDto update(Long id, UserDto client);
        //List<UserDto> findByPhonesContaining(String phone);
        //List<UserDto> findForNamesContaining(String firstName, String lastName);
        Page<UserDto> findAllPageable(Pageable pageable);
}
