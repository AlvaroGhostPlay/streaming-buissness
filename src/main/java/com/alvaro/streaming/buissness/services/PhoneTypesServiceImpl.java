package com.alvaro.streaming.buissness.services;

import com.alvaro.streaming.buissness.entities.PhoneType;
import com.alvaro.streaming.buissness.repositories.PhoneTypeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class PhoneTypesServiceImpl {

    @Autowired
    PhoneTypeRepository typeRepository;

    @Transactional(readOnly = true)
    public List<PhoneType> getAll() {
        return typeRepository.findAll();
    }
}
