package com.alvaro.streaming.buissness.services.client;

import com.alvaro.streaming.buissness.entities.Client;

import java.util.List;
import java.util.Optional;

public interface ClientService {
    List<Client> findAll();
    Optional<Client> findById(Long id);
    Client save(Client client);
    Optional<Client> deleteById(Long id);
    Optional<Client> update(Long id, Client client);

}
