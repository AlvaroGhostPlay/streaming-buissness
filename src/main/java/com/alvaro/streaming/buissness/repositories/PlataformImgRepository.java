package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.PlataformImg;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PlataformImgRepository extends JpaRepository<PlataformImg, Long> {
    List<PlataformImg> findAllByActivoTrueOrderByOrdenAsc();
    @Query(
            """
            Select pi from PlataformImg pi join fetch pi.product
            where pi.activo = true
            order by pi.orden asc 
            """
    )
    List<PlataformImg> findAllByOrderByOrdenAsc();
}
