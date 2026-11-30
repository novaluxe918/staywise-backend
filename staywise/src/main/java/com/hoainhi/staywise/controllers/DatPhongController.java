package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.DatPhongDTO;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.services.serviceimpl.DatPhongServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/dat-phong")
public class DatPhongController {

    @Autowired
    private DatPhongServiceImpl datPhongService;

    @PostMapping("/save")
    public ResponseEntity<?> saveDatPhong(@RequestBody DatPhongDTO dto,
                                          @AuthenticationPrincipal NguoiDung nguoiDung){
        return ResponseEntity.ok(datPhongService.taoDatPhong(dto, nguoiDung));
    }

}
