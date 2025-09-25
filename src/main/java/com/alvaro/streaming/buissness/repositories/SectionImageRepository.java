package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.SectionImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface SectionImageRepository extends JpaRepository<SectionImage, Long> {
    @Query(
            "select si from SectionImage si where si.type = ?1 and si.activate = true "
    )
    Optional<SectionImage> findByTipo(Long tipo);

    @Query(
            "select si from SectionImage si where si.type = ?1 and si.activate = true "
    )
    List<SectionImage> listByTipo(Long tipo);
}


