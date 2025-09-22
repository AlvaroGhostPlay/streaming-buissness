package com.alvaro.streaming.buissness.services.client;

import com.alvaro.streaming.buissness.entities.api.dto.ClientCreateReq;
import com.alvaro.streaming.buissness.entities.api.dto.ClientDto;
import com.alvaro.streaming.buissness.entities.api.dto.ClientUpdateReq;
import java.util.List;

public interface ClientDtoService {
    List<ClientDto> findAll();
    ClientDto findById(Long id);
    ClientDto save(ClientCreateReq client);
    ClientDto deleteById(Long id);
    ClientDto update(Long id, ClientUpdateReq client);
    List<ClientDto> findByPhonesContaining(String phone);
    List<ClientDto> findForNamesContaining(String firstName, String lastName);
}
