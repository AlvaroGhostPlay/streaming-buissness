package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.services.client.RegisterServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class RegisterController {

    @Autowired
    RegisterServiceImpl registerService;

    @PostMapping("/register")
    public Map<String, Object> registerUserClient(@Valid @RequestBody NewUserReq user){
        return registerService.saveClientUser(user);
    }

    @PostMapping("/register/change-password")
    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordReq req){
        return registerService.changePassword(req);
    }

    @PostMapping("/register/change-password-temp")
    public ResponseEntity<?> changePasswordTemp(@RequestBody ChangePass req){
        return registerService.changePasswordEmail(req);
    }

    @PostMapping("/contact-email")
    public ResponseEntity<?> contact(@Valid @RequestBody ContactEmail contact){
        System.out.println(contact.name());
        return registerService.contac(contact);
    }
}
