package com.alvaro.streaming.buissness.services.client;

import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.repositories.ClientRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class ClientStatusService {
    @Autowired
    ClientRepository clientRepo;

    @Transactional(readOnly = true)
    public List<ClientStatusDto> listClientStatuses() {
        List<ClientProductFlat> prodRows = clientRepo.fetchClientsWithProductsFlat();
        List<ClientPhoneFlat> phoneRows = clientRepo.fetchClientsWithPhonesFlat();

        LocalDate today = LocalDate.now();

        Map<Long, ClientBuilder> byClient = new HashMap<>();

        for (ClientProductFlat r: prodRows) {
            byClient.computeIfAbsent(r.clientId(),
                    id -> new ClientBuilder(r.clientId(), r.name(), r.lastname(), r.email()));

            if (r.productId() != null){
                String tag = computeTag(r.expiresAt(), today);
                Long days = returnDays(r.expiresAt(), today);
                byClient.get(r.clientId()).products.add(new ProductStatusDto(
                        r.productId(), r.productName(), r.price(),
                        r.renewedAt(), r.expiresAt(), tag, days
                ));
            }
        }

        // Clientes que solo aparezcan en la consulta de phones (sin filas en products)
        for (ClientPhoneFlat r : phoneRows) {
            byClient.computeIfAbsent(r.clientId(),
                    id -> new ClientBuilder(r.clientId(), r.name(), r.lastname(), r.email()));
        }

        // 2) Agregar teléfonos (evitar duplicados por si hay múltiples filas)
        for (ClientPhoneFlat r : phoneRows) {
            ClientBuilder b = byClient.get(r.clientId());
            if (r.phoneId() != null) {
                // dedup por id
                if (b.phoneIds.add(r.phoneId())) {
                    PhoneTypeDto phoneTypeDto = new PhoneTypeDto(r.typeCode(), r.typeName());
                    b.phones.add(new PhoneDto(r.phoneId(), r.number(), phoneTypeDto));
                }
            }
        }

        // 3) Para clientes sin productos, agrega un “producto virtual” con tag SIN_PRODUCTO
        for (ClientBuilder b : byClient.values()) {
            if (b.products.isEmpty()) {
                b.products.add(new ProductStatusDto(null, null, null, null, null, "SIN_PRODUCTO", 0L));
            }
            if (b.phones.isEmpty()) {
                b.phones.add(new PhoneDto(null, null, null));
            }
        }

        // 4) Construir DTO final
        List<ClientStatusDto> out = new ArrayList<>(byClient.size());
        for (ClientBuilder b : byClient.values()) {
            out.add(new ClientStatusDto(
                    b.clientId, b.name, b.lastname, b.email,
                    List.copyOf(b.products),
                    List.copyOf(b.phones)
            ));
        }
        return out;

    }

    private Long returnDays(LocalDate localDate, LocalDate today) {
        if (localDate == null) return null;
        return ChronoUnit.DAYS.between(today, localDate);
    }

    private String computeTag(java.time.LocalDate expiresAt, LocalDate today) {
        if (expiresAt == null) return "SIN_PRODUCTO";
        long days = ChronoUnit.DAYS.between(today, expiresAt);
        if (days < 0)  return "VENCIDO";
        if (days == 0) return "VENCE_HOY";
        // si quieres POR_VENCER:
         if (days <= 7) return "POR_VENCER";
        return "ACTIVO";
    }

    private static class ClientBuilder {
        final Long clientId;
        final String name;
        final String lastname;
        final String email;
        final List<ProductStatusDto> products = new ArrayList<>();
        final List<PhoneDto> phones = new ArrayList<>();
        final Set<Long> phoneIds = new HashSet<>();

        ClientBuilder(Long clientId, String name, String lastname, String email) {
            this.clientId = clientId; this.name = name; this.lastname = lastname; this.email = email;
        }
    }

}
