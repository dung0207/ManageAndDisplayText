// 1. LoiBaiHat.java – SỬA THÀNH NHƯ SAU
package com.example.baihat.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "LoiBaiHat")
@Data
@ToString(exclude = {"baiHat", "chiTiets"})
@EqualsAndHashCode(exclude = {"baiHat", "chiTiets"})
public class LoiBaiHat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_loi_bai_hat")
    private Integer idLoiBaiHat;

    @Column(name = "diep_khuc", columnDefinition = "NVARCHAR(MAX)")
    private String diepKhuc;

    @Column(name = "trang_thai")
    private boolean trangThai = true;

    // THÊM cascade = CascadeType.ALL + orphanRemoval
    @OneToOne(
            mappedBy = "loiBaiHat",
            cascade = CascadeType.ALL,        // QUAN TRỌNG NHẤT!!!
            orphanRemoval = true,
            fetch = FetchType.EAGER
    )
    @JsonIgnore
    private BaiHat baiHat;

    // THÊM cascade = CascadeType.ALL + orphanRemoval
    @OneToMany(
            mappedBy = "loiBaiHat",
            cascade = CascadeType.ALL,        // QUAN TRỌNG NHẤT!!!
            orphanRemoval = true,
            fetch = FetchType.LAZY
    )
    @JsonIgnore
    private Set<LoiBaiHatChiTiet> chiTiets = new HashSet<>();
}