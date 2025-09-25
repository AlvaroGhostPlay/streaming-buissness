package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.Hero;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HeroRepository extends JpaRepository<Hero, Long> {
    List<Hero> findAllByActivateTrueOrderByOrderAsc();
}
