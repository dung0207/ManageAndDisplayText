package com.example.baihat.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import com.example.baihat.entity.LoiBaiHatChiTiet;
import com.example.baihat.repository.LoiBaiHatChiTietRepository;
import com.example.baihat.repository.LoiBaiHatRepository;

import java.util.List;

@Service
public class LoiBaiHatChiTietService {
    @Autowired
    private LoiBaiHatChiTietRepository loiBaiHatChiTietRepository;

    public List<LoiBaiHatChiTiet> getAll(){
        return loiBaiHatChiTietRepository.findAll();
    }

    public LoiBaiHatChiTiet findById(Integer id){
        return loiBaiHatChiTietRepository.findById(id).orElse(null);
    }

    public List<LoiBaiHatChiTiet> findByLoiBaiHatId(Integer idLoiBaiHatChiTiet) {
        return loiBaiHatChiTietRepository.findByLoiBaiHat_IdLoiBaiHat(idLoiBaiHatChiTiet);
    }
}
