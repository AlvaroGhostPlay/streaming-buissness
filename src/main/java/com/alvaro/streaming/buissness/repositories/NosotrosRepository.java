package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.Nosotros;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface NosotrosRepository extends JpaRepository<Nosotros,Long> {
    @Query(
            "select n from Nosotros n where n.type = ?1 and n.activate = true "
    )
    List<Nosotros> findByTipo(Long tipo);
}
