package com.example.baihat.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.baihat.entity.LoiBaiHat;

import java.util.List;

// LoiBaiHatRepository.java
@Repository
public interface LoiBaiHatRepository extends JpaRepository<LoiBaiHat, Integer> {

        @Query("SELECT DISTINCT l FROM LoiBaiHat l " +
                "LEFT JOIN FETCH l.chiTiets ct " +
                "WHERE l.idLoiBaiHat IN :ids")
        List<LoiBaiHat> findByIdLoiBaiHatInWithChiTiet(@Param("ids") List<Integer> ids);

        @Query("SELECT DISTINCT l FROM LoiBaiHat l LEFT JOIN FETCH l.chiTiets")
        List<LoiBaiHat> findAllWithChiTiets();
}