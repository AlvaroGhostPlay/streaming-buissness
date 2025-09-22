package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.Client;
import com.alvaro.streaming.buissness.entities.api.dto.ClientPhoneFlat;
import com.alvaro.streaming.buissness.entities.api.dto.ClientProductFlat;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ClientRepository extends JpaRepository<Client, Long> {
    @EntityGraph(attributePaths = {"phones", "phones.type"})
    Optional<Client> findById(Long id);


    @EntityGraph(attributePaths = {"phones", "phones.type"})
    List<Client> findAll();

    @Query("""
        select distinct c
        from Client c
        join c.phones p
        where p.number like concat('%', :phone, '%')
        order by c.id asc 
    """)
    List<Client> findByPhonesContaining(@Param("phone") String phone);

    @Query("""
        select c
        from Client c
        where (:name is null or lower(c.name) like lower(concat('%', :name, '%')))
          and (:lastname is null or lower(c.lastname) like lower(concat('%', :lastname, '%')))
        order by c.id asc 
    """)
    List<Client> findForNamesContaining(@Param("name") String firstName, @Param("lastname") String lastName);

    // Clientes con suscripción (o no) → productos (aplanado)
    @Query("""
      select new com.alvaro.streaming.buissness.entities.api.dto.ClientProductFlat(
        c.id, c.name, c.lastname, c.email,
        p.id, p.productName, p.price,
        cp.renewedAt, cp.expiresAt
      )
      from Client c
      left join ClientProduct cp on cp.client = c
      left join Product p on cp.product = p
      order by c.lastname asc, c.name asc, p.productName asc
    """)
    List<ClientProductFlat> fetchClientsWithProductsFlat();

    // Clientes con sus teléfonos (aplanado)
    @Query("""
      select new com.alvaro.streaming.buissness.entities.api.dto.ClientPhoneFlat(
        c.id, c.name, c.lastname, c.email,
        ph.id, ph.number, pt.code, pt.name
      )
      from Client c
      left join c.phones ph
      left join ph.type pt
      order by c.lastname asc, c.name asc, ph.number asc
    """)
    List<ClientPhoneFlat> fetchClientsWithPhonesFlat();

}
