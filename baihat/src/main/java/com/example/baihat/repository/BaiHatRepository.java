package com.example.baihat.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import com.example.baihat.entity.BaiHat;

import java.util.List;

@Repository
public interface BaiHatRepository extends JpaRepository<BaiHat, Integer> {

    @Query("""
        SELECT b FROM BaiHat b 
        WHERE (:tenBaiHat IS NULL OR :tenBaiHat = '' OR UPPER(b.tenBaiHat) LIKE UPPER(CONCAT('%', :tenBaiHat, '%')))
          AND (:soTrang IS NULL OR b.soTrang = :soTrang)
          AND (:soSach IS NULL OR b.soSach = :soSach)
        """)
    List<BaiHat> searchAdvanced(
            @Param("tenBaiHat") String tenBaiHat,
            @Param("soTrang") Integer soTrang,
            @Param("soSach") Integer soSach
    );
}