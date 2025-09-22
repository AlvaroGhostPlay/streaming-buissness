package com.alvaro.streaming.buissness.entities.api.mapper;

import com.alvaro.streaming.buissness.entities.Phone;
import com.alvaro.streaming.buissness.entities.PhoneType;
import com.alvaro.streaming.buissness.entities.Role;
import com.alvaro.streaming.buissness.entities.User;
import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.repositories.PhoneTypeRepository;
import com.alvaro.streaming.buissness.repositories.RoleRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class UserMapper {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PhoneTypeRepository phoneTypeRepository;


    public UserDto toDto(User user) {
        Set<String> roles = user.getRoles().stream()
                .map(Role::getRole)
                .collect(Collectors.toCollection(LinkedHashSet::new));

            List<Phone> phones = new ArrayList<>();
        if (user.getClient().getPhones() != null) {
            for (Phone phone : user.getClient().getPhones()) {
                Phone p = new Phone();
                PhoneType t = attachPhoneType(phone);
                p.setId(phone.getId());
                p.setNumber(phone.getNumber());
                p.setClient(user.getClient());
                p.setType(t);

                phones.add(p);
            }
        }
        List<PhoneDto> phonesDto = new ArrayList<>();
        if (phones.size() > 0) {
            for (Phone phone : phones) {
                PhoneTypeDto t = new PhoneTypeDto(phone.getType().getCode(), phone.getType().getName());
                PhoneDto p = new PhoneDto(phone.getId(), phone.getNumber(), t);
                phonesDto.add(p);
            }
        }

        ClientDto clientDto = new ClientDto(
                user.getClient().getId(),
                user.getClient().getName(),
                user.getClient().getLastname(),
                user.getClient().getEmail(),
                phonesDto
        );

        return new UserDto(
                user.getId(),
                user.getUsername(),
                roles,
                clientDto);
    }

    /* ========= Apply Update (DTO -> entidad gestionada) ========= */
    public void applyUpdate(User u, UserUpdateReq req) {
        if (req.username() != null) u.setUsername(req.username());


        if (req.roles() != null) {
            Set<Role> managed = req.roles().stream()
                    .map(r -> roleRepository.findByName(r)
                            .orElseThrow(() -> new EntityNotFoundException("Role not found: " + r)))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            u.getRoles().clear();
            u.getRoles().addAll(managed);
        }
    }

    private PhoneType attachPhoneType(PhoneReq pr) {
        if (pr == null) throw new IllegalArgumentException("phone.type es obligatorio");

        //if (pr.type().id() != null) {
        //  return phoneTypeRepository.getReferenceById(pr.type().id()); // proxy gestionado
        //}
        if (pr.type().code() != null) {
            return phoneTypeRepository.findByCode(pr.type().code())
                    .orElseThrow(() -> new EntityNotFoundException("PhoneType code no existe: " + pr.type()));
        }
        throw new IllegalArgumentException("Debes enviar phone.typeId o phone.typeCode");
    }

    private PhoneType attachPhoneType(Phone pr) {
        if (pr == null) throw new IllegalArgumentException("phone.type es obligatorio");

        //if (pr.type().id() != null) {
        //  return phoneTypeRepository.getReferenceById(pr.type().id()); // proxy gestionado
        //}
        if (pr.getType().getCode() != null) {
            return phoneTypeRepository.findByCode(pr.getType().getCode())
                    .orElseThrow(() -> new EntityNotFoundException("PhoneType code no existe: " + pr.getType()));
        }
        throw new IllegalArgumentException("Debes enviar phone.typeId o phone.typeCode");
    }
}
