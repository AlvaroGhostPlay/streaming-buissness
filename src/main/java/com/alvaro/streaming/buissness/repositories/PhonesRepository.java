package com.alvaro.streaming.buissness.repositories;

import com.alvaro.streaming.buissness.entities.Phone;
import com.alvaro.streaming.buissness.entities.api.dto.PhoneAndType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface PhonesRepository extends JpaRepository<Phone,Long> {
    boolean existsByNumber(String number);

    @Query("""
        select new com.alvaro.streaming.buissness.entities.api.dto.PhoneAndType(phc.id, phc.number, pht.code, pht.name)
        from Phone phc
        left join PhoneType pht on phc.type = pht
        where phc.client.id = ?1
        """)
    List<PhoneAndType> findNumberByClientId(Long id);
}
