package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    @EntityGraph(attributePaths = {"roles", "client"})
    Optional<User> findById(Long id);


    @EntityGraph(attributePaths = {"roles", "client"})
    List<User> findAll();

    /*@Query("""
        select distinct u
        from User u
        join u.phones p
        where p.number like concat('%', :phone, '%')
        order by u.id asc 
    """)
    List<User> findByPhonesContaining(@Param("phone") String phone);

    /*@Query("""
        select u
        from User u
        where (:name is null or lower(u.name) like lower(concat('%', :name, '%')))
          and (:lastname is null or lower(u.lastname) like lower(concat('%', :lastname, '%')))
        order by u.id asc 
    """)
    List<User> findForNamesContaining(@Param("name") String firstName, @Param("lastname") String lastName);*/

    Optional<User> findByUsername(String username);

    @EntityGraph(attributePaths = {"roles", "client"})
    Page<User> findAll(Pageable pageable);
}
