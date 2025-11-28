package com.example.baihat.dto;

import lombok.Data;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.List;

@Data
public class UpdateLoiBaiHatRequest {

    @NotNull(message = "ID lời bài hát không được để trống")
    private Integer idLoiBaiHat;

    @NotBlank(message = "Tên bài hát không được để trống")
    @Size(max = 100, message = "Tên bài hát tối đa 100 ký tự")
    private String tenBaiHat;

    @Size(max = 50, message = "Tác giả tối đa 50 ký tự")
    private String tacGia;

    @Min(value = 1, message = "Số trang phải lớn hơn 0")
    private Integer soTrang;

    @Min(value = 1, message = "Số sách phải lớn hơn 0")
    private Integer soSach;

    @NotBlank(message = "Điệp khúc không được để trống")
    private String diepKhuc;

    private Boolean trangThai = true;

    @NotEmpty(message = "Phải có ít nhất 1 lời chi tiết")
    private List<ChiTietDTO> chiTiets;

    @Data
    public static class ChiTietDTO {
        private Integer idLoiBaiHatChiTiet; // null = mới, có giá trị = sửa

        @NotNull(message = "Thứ tự không được để trống")
        @Min(value = 1, message = "Thứ tự phải từ 1 trở lên")
        private Integer thuTu;

        @NotBlank(message = "Nội dung lời không được để trống")
        private String noiDung;
    }
}