package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.Product;
import com.alvaro.streaming.buissness.entities.api.dto.ClientProductFlat;
import com.alvaro.streaming.buissness.entities.api.dto.ProductAll;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    @Query("""
        select new com.alvaro.streaming.buissness.entities.api.dto.ProductAll(c.id, c.name, c.lastname, c.email, 
        cp.id, p.id, p.productName, p.price, cp.renewedAt, cp.expiresAt)
        from ClientProduct cp
        left join Client c on cp.client = c
        left join Product p on cp.product = p
        order by p.id asc
        """)
    List<ProductAll> findProductAndClients();

    @Query("""
        select new com.alvaro.streaming.buissness.entities.api.dto.ProductAll(c.id, c.name, c.lastname, c.email, 
        cp.id,p.id, p.productName, p.price, cp.renewedAt, cp.expiresAt)
        from ClientProduct cp
        left join Client c on cp.client = c
        left join Product p on cp.product = p
        where c.id = ?1 and p.id = ?2
        order by p.id asc
        """)
    ProductAll findProductAndClientsById(Long id, Long idProduct);

    @Query("""
        Select p from Product p
        where p.productName=?1
    """)
    Optional<Product> findByNameProoduct(String productName);
}
