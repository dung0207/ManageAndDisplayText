package com.example.baihat.service;

import com.example.baihat.dto.CreateBaiHatRequest;
import com.example.baihat.dto.LoiBaiHatDTO;
import com.example.baihat.dto.UpdateLoiBaiHatRequest;
import com.example.baihat.entity.BaiHat;
import com.example.baihat.entity.LoiBaiHatChiTiet;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.crossstore.ChangeSetPersister;
import org.springframework.stereotype.Service;

import com.example.baihat.entity.LoiBaiHat;
import com.example.baihat.repository.BaiHatRepository;
import com.example.baihat.repository.LoiBaiHatRepository;
import org.springframework.transaction.annotation.Transactional;

import javax.validation.Valid;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

// LoiBaiHatService.java
@Service
public class LoiBaiHatService {

    @Autowired private LoiBaiHatRepository loiBaiHatRepository;
    @Autowired private BaiHatRepository baiHatRepository;

    public List<LoiBaiHatDTO> getAllDTO() {
        return loiBaiHatRepository.findAllWithChiTiets()
                // bắt đầu Stream: chuyển danh sách entity thành 1 luồng dữ liệu
                .stream()
                // xử lý map: ánh xạ từng entity loiBaiHat trong luồng thành loiBaiHatDTO (gọi toDTO)
                .map(this::toDTO)
                // thu thập các dto đã ánh xạ thành 1 list và trả về
                .toList();
    }
    public LoiBaiHatDTO getById (Integer id) {
        LoiBaiHat entity = loiBaiHatRepository.findById(id).orElse(null);
        return this.toDTO(entity);
    }

    public List<LoiBaiHatDTO> search(String tenBaiHat, Integer soTrang, Integer soSach) {

        List<BaiHat> baiHats = baiHatRepository.searchAdvanced(tenBaiHat,soTrang,soSach);
        // kiểm tra nếu danh sách bài hát rỗng(isEmpty) trả về danh sách rỗng(emptyList)
        if (baiHats.isEmpty()) {
            return Collections.emptyList();
        }
        // lấy id lời bài hát(list kiểu integer)
        List<Integer> ids = baiHats.stream() // bắt đầu stream từ danh sách tìm được
                // xử lý map: với mỗi bài hát chỉ get idLoiBaiHat
                .map(b -> b.getLoiBaiHat().getIdLoiBaiHat())
                // thu thạp các id đó vào 1 list kiểu integer
                .collect(Collectors.toList());
        // lấy đầy đủ dữ liệu có chi tiet loi(ids từ danh sách ids trên)
        return loiBaiHatRepository.findByIdLoiBaiHatInWithChiTiet(ids)
                // xử ly chuyển danh sách entity thành 1 luồng dữ liệu rồi ánh xạ nó thành kiểu dto và trả về list
                .stream()
                .map(this::toDTO)
                .toList();
    }

    private LoiBaiHatDTO toDTO(LoiBaiHat l) {
        LoiBaiHatDTO dto = new LoiBaiHatDTO();
        dto.setIdLoiBaiHat(l.getIdLoiBaiHat());
        dto.setDiepKhuc(l.getDiepKhuc());
        dto.setTrangThai(l.isTrangThai());

        if (l.getBaiHat() != null) {
            var bh = new LoiBaiHatDTO.BaiHatInfo();
            bh.setIdBaiHat(l.getBaiHat().getIdBaiHat());
            bh.setTenBaiHat(l.getBaiHat().getTenBaiHat());
            bh.setTacGia(l.getBaiHat().getTacGia());
            bh.setSoTrang(l.getBaiHat().getSoTrang());
            bh.setSoSach(l.getBaiHat().getSoSach());
            dto.setBaiHat(bh);
        }

        var chiTietInfos = l.getChiTiets().stream()
                .sorted(Comparator.comparingInt(LoiBaiHatChiTiet::getThuTu))
                .map(ct -> {
                    var info = new LoiBaiHatDTO.LoiBaiHatChiTietInfo();
                    info.setIdLoiBaiHatChiTiet(ct.getIdLoiBaiHatChiTiet());
                    info.setThuTu(ct.getThuTu());
                    info.setNoiDung(ct.getNoiDung());
                    return info;
                })
                .toList();
        dto.setChiTiets(chiTietInfos);

        return dto;
    }
    @Transactional
    public LoiBaiHatDTO create(@Valid CreateBaiHatRequest request) {
        // BƯỚC 1: tạo 1 đối tượng lời bài hát
        LoiBaiHat loiBaiHat = new LoiBaiHat();
        loiBaiHat.setDiepKhuc(request.getDiepKhuc());
        loiBaiHat.setTrangThai(loiBaiHat.isTrangThai());
        // lúc này LoiBaiHat chưa có ID, chưa lưu vào db chỉ tồn tại trong RAM
        // BƯỚC 2: Tạo đối tượng Baihat và gán ngược về LoiBaiHat
        BaiHat baiHat = new BaiHat();
        baiHat.setTenBaiHat(request.getTenBaiHat());
        baiHat.setTacGia(request.getTacGia());
        baiHat.setSoTrang(request.getSoTrang());
        baiHat.setSoSach(request.getSoSach());
        // QUAN TRỌNG gán ngược từ BaiHat -> LoiBaiHat
        // vì @OnetoOne ở bài hát bên owning side (có @JoinColumn)
        baiHat.setLoiBaiHat(loiBaiHat);
        // gán xuôi từ LoiBaiHat -> BaiHat(Không bắt buojc nhưng tốt logic)
        loiBaiHat.setBaiHat(baiHat);

        // BƯỚC 3 tạo từng lời chi tiết rồi gán ngược về Lời Bài hát
        // vì 1 lời bài hát có nhiều chi tiết nên phải tapjnvongf lặp
        for(CreateBaiHatRequest.ChiTietDTO ctDTO: request.getChiTiets()){
            LoiBaiHatChiTiet baiHatChiTiet = new LoiBaiHatChiTiet();
            baiHatChiTiet.setThuTu(ctDTO.getThuTu());
            baiHatChiTiet.setNoiDung(ctDTO.getNoiDung());

            baiHatChiTiet.setLoiBaiHat(loiBaiHat);

            loiBaiHat.getChiTiets().add(baiHatChiTiet);
        }

        LoiBaiHat saved = loiBaiHatRepository.save(loiBaiHat);

        return toDTO(saved);
    }
    @Transactional
    public LoiBaiHatDTO update(@Valid UpdateLoiBaiHatRequest request) {
        // 1. Tìm LoiBaiHat theo ID
        LoiBaiHat loiBaiHat = loiBaiHatRepository.findById(request.getIdLoiBaiHat())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy bài hát với ID: " + request.getIdLoiBaiHat()));

        // 2. Cập nhật thông tin cơ bản
        loiBaiHat.setDiepKhuc(request.getDiepKhuc());
        loiBaiHat.setTrangThai(request.getTrangThai() != null ? request.getTrangThai() : true);

        // 3. Cập nhật BaiHat
        BaiHat baiHat = loiBaiHat.getBaiHat();
        if (baiHat == null) {
            baiHat = new BaiHat();
            loiBaiHat.setBaiHat(baiHat);
            baiHat.setLoiBaiHat(loiBaiHat);
        }
        baiHat.setTenBaiHat(request.getTenBaiHat());
        baiHat.setTacGia(request.getTacGia());
        baiHat.setSoTrang(request.getSoTrang());
        baiHat.setSoSach(request.getSoSach());

        // 4. XÓA TẤT CẢ chi tiết cũ (vì dễ hơn là so sánh)
        loiBaiHat.getChiTiets().clear();

        // 5. Thêm lại chi tiết mới từ request
        for (UpdateLoiBaiHatRequest.ChiTietDTO ctDto : request.getChiTiets()) {
            LoiBaiHatChiTiet chiTiet = new LoiBaiHatChiTiet();
            chiTiet.setThuTu(ctDto.getThuTu());
            chiTiet.setNoiDung(ctDto.getNoiDung());
            chiTiet.setLoiBaiHat(loiBaiHat); // gán ngược

            loiBaiHat.getChiTiets().add(chiTiet);
        }

        // 6. Save → cascade tự động update hết (nhờ CascadeType.ALL + orphanRemoval = true)
        LoiBaiHat updated = loiBaiHatRepository.save(loiBaiHat);

        return toDTO(updated);
    }
}