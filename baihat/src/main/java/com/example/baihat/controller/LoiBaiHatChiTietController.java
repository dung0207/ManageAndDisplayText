package com.example.baihat.controller;

import com.example.baihat.repository.LoiBaiHatChiTietRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.baihat.entity.LoiBaiHatChiTiet;
import com.example.baihat.service.LoiBaiHatChiTietService;
import com.example.baihat.service.LoiBaiHatService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/loi-bai-hat-chi-tiet")
public class LoiBaiHatChiTietController {
    @Autowired
    private LoiBaiHatChiTietService service;

    @GetMapping
    public ResponseEntity<List<LoiBaiHatChiTiet>> getAll(){
        List<LoiBaiHatChiTiet> loiBaiHatChiTiets = service.getAll();
        return ResponseEntity.ok(loiBaiHatChiTiets);
    }
    @GetMapping("/{idLoiBaiHat}")
    public ResponseEntity<List<LoiBaiHatChiTiet>> getByLoiBaiHatId(@PathVariable Integer idLoiBaiHatChiTiet) {
        List<LoiBaiHatChiTiet> list = service.findByLoiBaiHatId(idLoiBaiHatChiTiet);
        return ResponseEntity.ok(list);
    }
    @Autowired
    private LoiBaiHatChiTietRepository chiTietRepository;

    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Integer id) {
        if (!chiTietRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        chiTietRepository.deleteById(id);

        return ResponseEntity.ok(
                Map.of("message", "Xóa lời chi tiết thành công!", "id", id)
        );
    }
}
