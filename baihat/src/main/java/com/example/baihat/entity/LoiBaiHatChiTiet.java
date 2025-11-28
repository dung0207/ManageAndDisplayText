// 3. LoiBaiHatChiTiet.java
package com.example.baihat.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "LoiBaiHatChiTiet")
@Data
@ToString(exclude = "loiBaiHat")
@EqualsAndHashCode(exclude = "loiBaiHat")
public class LoiBaiHatChiTiet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_loi_bai_hat_chi_tiet")
    private Integer idLoiBaiHatChiTiet;

    @Column(name = "thu_tu")
    private Integer thuTu;

    @Column(name = "noi_dung")
    private String noiDung;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_loi_bai_hat", referencedColumnName = "id_loi_bai_hat")
    private LoiBaiHat loiBaiHat;
}