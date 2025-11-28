package com.example.baihat.controller;

import com.example.baihat.dto.CreateBaiHatRequest;
import com.example.baihat.dto.LoiBaiHatDTO;
import com.example.baihat.dto.UpdateLoiBaiHatRequest;
import com.example.baihat.repository.LoiBaiHatRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.example.baihat.service.LoiBaiHatService;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loi-bai-hat")
public class LoiBaiHatController {

    @Autowired private LoiBaiHatService service;
    @Autowired private LoiBaiHatRepository loiBaiHatRepository;

    @GetMapping
    public ResponseEntity<List<LoiBaiHatDTO>> getAll() {
        return ResponseEntity.ok(service.getAllDTO());
    }

    // LoiBaiHatController.java
    @GetMapping("/{id}")
    public ResponseEntity<LoiBaiHatDTO> getById(@PathVariable Integer id) {
        LoiBaiHatDTO dto = service.getById(id); // bạn đã có hàm này rồi
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/search")
    @Transactional(readOnly = true)
    public ResponseEntity<List<LoiBaiHatDTO>> search(
            @RequestParam(required = false) String tenBaiHat,
            @RequestParam(required = false) Integer soTrang,
            @RequestParam(required = false) Integer soSach
    ) {
        List<LoiBaiHatDTO> result = service.search(tenBaiHat, soTrang, soSach);
        return ResponseEntity.ok(result);
    }
    @PostMapping
    public ResponseEntity<LoiBaiHatDTO> create(@Valid @RequestBody CreateBaiHatRequest request){
        LoiBaiHatDTO result = service.create(request);
        return ResponseEntity.ok(result);
    }
    @PutMapping("/{id}")
    public ResponseEntity<LoiBaiHatDTO> update(
            @PathVariable Integer id,
            @Valid @RequestBody UpdateLoiBaiHatRequest request) {

        // Đảm bảo ID trong path và body giống nhau (bảo mật)
        if (!id.equals(request.getIdLoiBaiHat())) {
            throw new IllegalArgumentException("ID trong URL và body không khớp!");
        }

        LoiBaiHatDTO result = service.update(request);
        return ResponseEntity.ok(result);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        try {
            // Kiểm tra tồn tại
            if (!loiBaiHatRepository.existsById(id)) {
                return ResponseEntity.notFound().build();
            }

            // XÓA → cascade tự động xóa BaiHat + tất cả LoiBaiHatChiTiet
            loiBaiHatRepository.deleteById(id);

            return ResponseEntity.ok()
                    .body(Map.of("message", "Xóa bài hát thành công!", "id", id));
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("error", "Không thể xóa bài hát: " + e.getMessage()));
        }
    }
}