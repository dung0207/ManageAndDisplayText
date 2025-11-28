package com.example.baihat.service;

import com.example.baihat.entity.BaiHat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.example.baihat.repository.BaiHatRepository;
import com.example.baihat.repository.LoiBaiHatRepository;

import java.util.List;

@Service
public class BaiHatService {
    @Autowired
    private BaiHatRepository baiHatRepository;
    @Autowired
    private LoiBaiHatRepository loiBaiHatRepository;


    public List<BaiHat> getAll(){
        return baiHatRepository.findAll();
    }
    public BaiHat findById(Integer id){
        return baiHatRepository.findById(id).orElse(null);
    }


}
