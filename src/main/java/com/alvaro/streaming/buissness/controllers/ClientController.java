package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.entities.api.dto.ClientCreateReq;
import com.alvaro.streaming.buissness.entities.api.dto.ClientDto;
import com.alvaro.streaming.buissness.entities.api.dto.ClientUpdateReq;
import com.alvaro.streaming.buissness.services.client.ClientDtoService;
import com.alvaro.streaming.buissness.services.client.ClientStatusService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
public class ClientController {
    @Autowired
    ClientDtoService clientService;

    @Autowired
    private ClientStatusService service;

    @GetMapping("/clients")
    public ResponseEntity<?> getClients(){
        return ResponseEntity.ok(clientService.findAll());
    }

    @GetMapping("/client/{id}")
    public ResponseEntity<?> getClient(@PathVariable Long id){
        ClientDto clientOptional = clientService.findById(id);
        if (clientOptional != null){
            return ResponseEntity.ok(clientOptional);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/client")
    public ResponseEntity<?> addClient(@RequestBody ClientCreateReq client){
        System.out.println(client);
        return ResponseEntity.status(201).body(clientService.save(client));
    }

    @PutMapping("/client/{id}")
    public ResponseEntity<?> updateClient(@PathVariable Long id, @RequestBody ClientUpdateReq client){
        ClientDto clientOp = clientService.update(id, client);
        if (clientOp != null){
            return ResponseEntity.ok(clientOp);
        }
        return ResponseEntity.notFound().build();
    }

    @DeleteMapping("client/{id}")
    public ResponseEntity<?> deleteClient(@PathVariable Long id){
        ClientDto clienteOptional= clientService.deleteById(id);
        if (clienteOptional != null){
            return ResponseEntity.ok(clienteOptional);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/clients/by-name")
    public ResponseEntity<?> clientsByNameLastname(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String lastname
    ) {
        return ResponseEntity.ok(clientService.findForNamesContaining(name, lastname));
    }

    // 2) Filtro por teléfono → lista de ClienteDto
    @GetMapping("/clients/by-phone") //Modificar para que traiga los productos ya que filtra por telefono
    public ResponseEntity<?> clientsByPhone(@RequestParam String phone) {
        return ResponseEntity.ok(clientService.findByPhonesContaining(phone));
    }


    @GetMapping("/clients/status") //modificarlo para que me traiga los dias a vencer y que sea de uno en uno este usare al consultar los productos con clientes
    public ResponseEntity<?> getClientStatuses() {
        return ResponseEntity.ok(service.listClientStatuses());
    }

}
