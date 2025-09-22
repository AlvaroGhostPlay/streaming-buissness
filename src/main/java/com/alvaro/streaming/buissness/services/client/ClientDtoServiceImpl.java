package com.alvaro.streaming.buissness.services.client;

import com.alvaro.streaming.buissness.entities.Client;
import com.alvaro.streaming.buissness.entities.api.dto.ClientCreateReq;
import com.alvaro.streaming.buissness.entities.api.dto.ClientDto;
import com.alvaro.streaming.buissness.entities.api.dto.ClientUpdateReq;
import com.alvaro.streaming.buissness.entities.api.mapper.ClientMapper;
import com.alvaro.streaming.buissness.repositories.ClientRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ClientDtoServiceImpl implements ClientDtoService {

    @Autowired
    ClientRepository clientRepository;

    @Autowired
    ClientMapper clientMapper;

    @Transactional(readOnly = true)
    @Override
    public List<ClientDto> findAll() {
        return clientRepository.findAll().stream()
                .map(clientMapper::toDto)
                .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public ClientDto findById(Long id) {
        Client client = clientRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        return clientMapper.toDto(client);
    }

    @Transactional
    @Override
    public ClientDto save(ClientCreateReq client) {
        Client client1 = clientMapper.fromClientReq(client);
        return clientMapper.toDto(clientRepository.save(client1));
    }

    @Transactional
    @Override
    public ClientDto deleteById(Long id) {
        Client client = clientRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        client.getPhones().clear();
        clientRepository.delete(client);
        return clientMapper.toDto(client);
    }

    @Transactional
    @Override
    public ClientDto update(Long id, ClientUpdateReq client) {
        Client client1 = clientRepository.findById(id).orElseThrow(EntityNotFoundException::new);
        clientMapper.applyUpdate(client1, client);
        return clientMapper.toDto(client1);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> findByPhonesContaining(String phone) {
        String term = norm(phone);
        return clientRepository.findByPhonesContaining(term).stream()
                .map(clientMapper::toDto)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ClientDto> findForNamesContaining(String firstName, String lastName) {
        return clientRepository.findForNamesContaining(norm(firstName), norm(lastName)).stream()
                .map(clientMapper::toDto)
                .toList();
    }

    private String norm(String s) {
        return (s == null || s.isBlank()) ? null : s.trim();
    }
}
