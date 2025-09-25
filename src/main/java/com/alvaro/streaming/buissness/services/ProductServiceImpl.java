package com.alvaro.streaming.buissness.services;

import com.alvaro.streaming.buissness.entities.Client;
import com.alvaro.streaming.buissness.entities.ClientProduct;
import com.alvaro.streaming.buissness.entities.Phone;
import com.alvaro.streaming.buissness.entities.Product;
import com.alvaro.streaming.buissness.entities.api.dto.*;
import com.alvaro.streaming.buissness.repositories.ClientProductRepository;
import com.alvaro.streaming.buissness.repositories.ClientRepository;
import com.alvaro.streaming.buissness.repositories.PhonesRepository;
import com.alvaro.streaming.buissness.repositories.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ProductServiceImpl {

    @Autowired
    ClientRepository clientRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    ClientProductRepository clientProductRepository;

    @Autowired
    PhonesRepository phonesClientsRepository;

    @Transactional(readOnly = true)
    public List<ProductClientAndPhone> findProductAndClient(){

        List<ProductClientAndPhone> productClientAndPhones = new ArrayList();

        List<ProductAll> clients= productRepository.findProductAndClients();
        for (ProductAll productDtoClient : clients) {
            if (productDtoClient != null) {
                ProductClientAndPhone productClientAndPhone;
                ClientProductDto clientProductDto = toClientProductDto(productDtoClient);
                if (productDtoClient.clientId() != null) {
                    List<PhoneAndType> phones = phonesClientsRepository.findNumberByClientId(productDtoClient.clientId());
                    productClientAndPhone = new ProductClientAndPhone(clientProductDto, phones);
                }else {
                    productClientAndPhone = new ProductClientAndPhone(clientProductDto, null);
                }
                productClientAndPhones.add(productClientAndPhone);

            }
        }

        return productClientAndPhones;
    }

    @Transactional(readOnly = true)
    public ProductClientAndPhone findProductAndClientById(Long id, Long prodctId) {
        ProductAll productClient = productRepository.findProductAndClientsById(id, prodctId);
        if (productClient != null) {
            ClientProductDto clientProductDto = toClientProductDto(productClient);
            if (productClient.clientId() != null) {
                List<PhoneAndType> phones = phonesClientsRepository.findNumberByClientId(id);
                return  new ProductClientAndPhone(clientProductDto, phones);
            }else
                return new ProductClientAndPhone(clientProductDto, null);
        }
        return null;
    }

    @Transactional(readOnly = true)
    public List<Product> getAllProducts(){
        return productRepository.findAll();
    }

    @Transactional
    public ProductClientAndPhone create(ProductDtoReq req) {
        LocalDate date = LocalDate.now();
        LocalDate newDateEx = date.plusMonths(req.months());

        Client client = clientRepository.findById(req.clientId()).orElseThrow( () -> new RuntimeException("no se encontro el cliente") );
        Product product = productRepository.findByNameProoduct(req.namePrtoduct()).orElseThrow(() -> new RuntimeException("no se encontro el producto") );
        ClientProduct clientProduct =new ClientProduct();

        clientProduct.setProduct(product);
        clientProduct.setClient(client);
        clientProduct.setRenewedAt(LocalDate.now());
        clientProduct.setExpiresAt(newDateEx);

        List<PhoneAndType> phoneAndTypes =new ArrayList<>();

        for (Phone phc: client.getPhones()){
            if (phc.getId() != null){
                PhoneAndType pho = new PhoneAndType(phc.getId(), phc.getNumber(), phc.getType().getCode(), phc.getType().getName());
                phoneAndTypes.add(pho);
            }
        }

        ProductDto productDto = new ProductDto(clientProduct.getId(), product.getId(), product.getProducName(), product.getPrice(),clientProduct.getRenewedAt(), clientProduct.getExpiresAt());
        ClientProductDto clientProductFlat =
                new ClientProductDto(client.getId(), client.getName(), client.getLastname(), client.getEmail(), productDto);

        clientProductRepository.save(clientProduct);
        return new ProductClientAndPhone(clientProductFlat,phoneAndTypes);
    }

    @Transactional
    public ProductClientAndPhone update(ProductDtoReq request) {
        ClientProduct existing = clientProductRepository.findById(request.idCorr())
                .orElseThrow(() -> new RuntimeException("Relación cliente-producto no encontrada"));

        // Actualizamos los campos que nos interesa
        if (request.months() != null) {
            LocalDate date = existing.getExpiresAt();
            LocalDate newDateEx = date.plusMonths(request.months());
            existing.setRenewedAt(LocalDate.now());
            existing.setExpiresAt(newDateEx);
        }

        Client client = existing.getClient();
        Product product = existing.getProduct();

        List<PhoneAndType> phoneAndTypes =new ArrayList<>();

        for (Phone phc: client.getPhones()){
            if (phc.getId() != null){
                PhoneAndType pho = new PhoneAndType(phc.getId(), phc.getNumber(), phc.getType().getCode(), phc.getType().getName());
                phoneAndTypes.add(pho);
            }
        }

        ProductDto productDto = new ProductDto(existing.getId(), product.getId(), product.getProducName(), product.getPrice(),existing.getRenewedAt(), existing.getExpiresAt());
        ClientProductDto clientProductFlat =
                new ClientProductDto(client.getId(), client.getName(), client.getLastname(), client.getEmail(), productDto);

        return new ProductClientAndPhone(clientProductFlat,phoneAndTypes);
    }

    @Transactional
    public ClientProductFlat remove(Long id) {
        ClientProduct existing = clientProductRepository.findById(id).orElseThrow(() -> new RuntimeException("No existe en la base de datos"));

        if (existing.getExpiresAt().isAfter(LocalDate.now())){
            return null;
        }

        clientProductRepository.delete(existing);
         return new ClientProductFlat(
                existing.getClient().getId(),
                existing.getClient().getName(),
                existing.getClient().getLastname(),
                existing.getClient().getEmail(),
                existing.getProduct().getId(),
                existing.getProduct().getProducName(),
                existing.getProduct().getPrice(),
                existing.getRenewedAt(),
                existing.getExpiresAt()
        );
    }

    private ClientProductDto toClientProductDto(ProductAll productDtoClient) {
        ProductDto dto1 = new ProductDto(productDtoClient.idCorr(), productDtoClient.productId(), productDtoClient.productName(), productDtoClient.price(),productDtoClient.renewedAt(),productDtoClient.expiresAt());
        return new ClientProductDto (productDtoClient.clientId(), productDtoClient.name(), productDtoClient.lastname(), productDtoClient.email(),dto1);
    }
}
