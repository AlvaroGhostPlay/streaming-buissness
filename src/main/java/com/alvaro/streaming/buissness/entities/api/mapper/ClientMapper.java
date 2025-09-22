package com.alvaro.streaming.buissness.entities.api.mapper;

import com.alvaro.streaming.buissness.entities.*;
import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.repositories.PhoneTypeRepository;
import com.alvaro.streaming.buissness.repositories.PhonesRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class ClientMapper {
    @Autowired
    PhoneTypeRepository phoneTypeRepository;

    @Autowired
    PhonesRepository phoneClientRepo;

    public ClientDto toDto(Client client) {
        List<PhoneDto> phones = new ArrayList<>();
        if (client.getPhones() != null) {
            phones = client.getPhones().stream()
                    .map(this::toDto)
                    .toList();
        }

        return new ClientDto(
                client.getId(),
                client.getName(),
                client.getLastname(),
                client.getEmail(),
                phones
        );
    }

    private PhoneDto toDto(Phone p) {
        PhoneTypeDto typeDTO = null;
        if (p.getType() != null) {
            PhoneType t = p.getType(); // viene inicializado por EntityGraph
            typeDTO = new PhoneTypeDto(t.getCode(),t.getName());
            //typeDTO = new PhoneTypeDto(t.getId(), t.getCode(), t.getName());
        }
        return new PhoneDto(p.getId(), p.getNumber(), typeDTO);
    }

    public Client fromClientReq(ClientCreateReq client) {
        Client c = new Client();
        c.setLastname(client.lastname());
        c.setName(client.name());
        c.setEmail(client.email());

        if (c.getPhones() != null) {
            List<Phone> phones = new ArrayList<>();
            for (PhoneReq pho: client.phones()){
                Phone p = new Phone();
                p.setNumber(pho.number());
                p.setType(attachPhoneType(pho));
                p.setClient(c);
                phones.add(p);
            }
            c.setPhones(phones);
        }
        return c;
    }

    public void applyUpdate(Client u, ClientUpdateReq req) {
        if (req.name() != null) u.setName(req.name());
        if (req.lastname() != null) u.setLastname(req.lastname());
        if (req.email() != null) u.setEmail(req.email());

        Map<Long, Phone> existentesPorId = u.getPhones().stream()
                .filter(p -> p.getId() != null)
                .collect(Collectors.toMap(Phone::getId, p -> p));

        Set<Long> vistos = new HashSet<>();

        if (req.phones() != null) {
            for (PhoneReq pr : req.phones()) {
                if (pr.id() != null) {
                    // editar existente
                    Phone p = existentesPorId.get(pr.id());
                    if (p == null) throw new EntityNotFoundException("Phone not found: " + pr.id());

                    if (pr.number() != null) p.setNumber(pr.number());
                    if ((pr.type().code() != null && !pr.type().code().isBlank())) {
                    //if (pr.type().id() != null || (pr.type().code() != null && !pr.type().code().isBlank())) {
                        p.setType(attachPhoneType(pr));
                    }
                    vistos.add(pr.id());
                } else {
                    // nuevo -> validar duplicados globales si tu regla lo exige
                    if (phoneClientRepo.existsByNumber(pr.number())) {
                        throw new IllegalArgumentException("El número ya existe: " + pr.number());
                    }
                    Phone nuevo = new Phone();
                    nuevo.setClient(u);
                    nuevo.setNumber(pr.number());
                    nuevo.setType(attachPhoneType(pr)); // type es obligatorio en nuevos
                    u.addPhone(nuevo); // helper que setea ambos lados
                }
            }
        }
        u.getPhones().removeIf(p -> p.getId() != null && !vistos.contains(p.getId()));
    }



    private PhoneType attachPhoneType(PhoneReq phone) {
        if (phone == null) throw new IllegalArgumentException("phone.type es obligatorio");
        //if (phone.type().id() != null) {
          //  return phoneTypeRepository.getReferenceById(phone.type().id()); // proxy gestionado
        //}
        if (phone.type().code() != null) {
            return phoneTypeRepository.findByCode(phone.type().code())
                    .orElseThrow(() -> new EntityNotFoundException("PhoneType code no existe: " + phone.type().code()));
        }
        throw new EntityNotFoundException("PhoneType no existe: " + phone.type().code());
    }
}
