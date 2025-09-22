package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.ClientProduct;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientProductRepository extends JpaRepository<ClientProduct, Long> {
}
