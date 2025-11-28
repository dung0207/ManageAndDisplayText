// 2. BaiHat.java
package com.example.baihat.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "BaiHat")
@Data
@ToString(exclude = "loiBaiHat")
@EqualsAndHashCode(exclude = "loiBaiHat")   // LOẠI BỎ loiBaiHat KHỎI hashCode
public class BaiHat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_bai_hat")
    private Integer idBaiHat;

    @Column(name = "ten_bai_hat")
    private String tenBaiHat;

    @Column(name = "tac_gia")
    private String tacGia;

    @Column(name = "so_trang")
    private Integer soTrang;

    @Column(name = "so_sach")
    private Integer soSach;

    @OneToOne
    @JoinColumn(name = "id_loi_bai_hat", referencedColumnName = "id_loi_bai_hat")
    @JsonIgnore                     // NGĂN vòng lặp JSON
    private LoiBaiHat loiBaiHat;
}