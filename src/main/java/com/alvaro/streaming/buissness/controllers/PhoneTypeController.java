package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.services.PhoneTypesServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PhoneTypeController {

    @Autowired
    private PhoneTypesServiceImpl phoneTypesService;

    @GetMapping("/phone-types")
    public ResponseEntity<?> getPhoneTypes() {
        return ResponseEntity.ok().body(phoneTypesService.getAll());
    }
}
