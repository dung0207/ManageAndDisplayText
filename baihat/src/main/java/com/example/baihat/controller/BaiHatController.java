package com.example.baihat.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.example.baihat.entity.BaiHat;
import com.example.baihat.service.BaiHatService;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/bai-hat")
public class BaiHatController {
    @Autowired
    private BaiHatService baiHatService;

    @GetMapping
    public ResponseEntity<List<BaiHat>> getAllBaiHat(){
        List<BaiHat> baihats = baiHatService.getAll();
        return ResponseEntity.ok(baihats);
    }

    @GetMapping("/{id}")
    public ResponseEntity<BaiHat> getBaiHatById(@PathVariable("id") Integer id){
        BaiHat baiHat = baiHatService.findById(id);
        return ResponseEntity.ok(baiHat);
    }
}
