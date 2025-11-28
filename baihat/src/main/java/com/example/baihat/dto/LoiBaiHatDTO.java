package com.example.baihat.dto;

import lombok.Data;
import java.util.List;

@Data
public class LoiBaiHatDTO {
    private Integer idLoiBaiHat;
    private String diepKhuc;
    private boolean trangThai;

    private BaiHatInfo baiHat;
    private List<LoiBaiHatChiTietInfo> chiTiets;

    @Data
    public static class BaiHatInfo {
        private Integer idBaiHat;
        private String tenBaiHat;
        private String tacGia;
        private Integer soTrang;
        private Integer soSach;
    }

    @Data
    public static class LoiBaiHatChiTietInfo {
        private Integer idLoiBaiHatChiTiet;
        private Integer thuTu;
        private String noiDung;
    }
}