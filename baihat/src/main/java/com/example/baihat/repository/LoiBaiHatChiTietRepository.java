package com.example.baihat.repository;

import com.example.baihat.entity.LoiBaiHatChiTiet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface LoiBaiHatChiTietRepository extends JpaRepository<LoiBaiHatChiTiet,Integer> {
    List<LoiBaiHatChiTiet> findByLoiBaiHat_IdLoiBaiHat(Integer idLoiBaiHatChiTiet);
}
