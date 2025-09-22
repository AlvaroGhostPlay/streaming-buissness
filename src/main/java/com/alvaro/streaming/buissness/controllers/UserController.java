package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.entities.api.dto.UserCreateReq;
import com.alvaro.streaming.buissness.entities.api.dto.UserDto;
import com.alvaro.streaming.buissness.entities.api.dto.UserUpdateReq;
import com.alvaro.streaming.buissness.services.user.UserServiceDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin(origins = {"http://localhost:4200/"})
public class UserController {

    @Autowired
    UserServiceDto userService;

    @GetMapping("/users/{page}")
    public ResponseEntity<org.springframework.data.domain.Page<UserDto>> getUsers(
            org.springframework.data.domain.Pageable pageable) {
        return ResponseEntity.ok(userService.findAllPageable(pageable));
    }

    @GetMapping("/users")
    public ResponseEntity<?> getListUsers() {
        return ResponseEntity.status(200).body(userService.findAll());
    }

    @GetMapping("/users/page/{page}")
    public ResponseEntity<?> listPageable(@PathVariable Integer page) {
        Pageable pageable = PageRequest.of(page, 3);
        return ResponseEntity.status(200).body(userService.findAllPageable(pageable));
    }

    @GetMapping("/user/{id}")
    public ResponseEntity<?> getUser(@PathVariable Long id) {
        return ResponseEntity.status(200).body(userService.findById(id));
    }

    @PostMapping("/user")
    public ResponseEntity<?> createUser(@RequestBody UserCreateReq user) {
        return ResponseEntity.status(201).body(userService.save(user));
    }

    @PutMapping("/user/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @RequestBody UserDto user) {
        UserDto userOptional = userService.update(id, user);
        if(userOptional != null) {
            return ResponseEntity.status(200).body(userOptional);
        }
        return ResponseEntity.status(404).body("User not found");
    }

    @DeleteMapping("user/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        UserDto userOptional = userService.deleteById(id);
        if(userOptional != null) {
            return ResponseEntity.status(200).body(userOptional);
        }
        return ResponseEntity.status(404).body("User not found");
    }
}
