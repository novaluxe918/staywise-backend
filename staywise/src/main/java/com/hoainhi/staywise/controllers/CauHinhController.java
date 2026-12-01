package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.config.CauHinhDatPhong;
import com.hoainhi.staywise.dtos.CauHinhDatPhongDTO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/cau-hinh")
public class CauHinhController {

    @Autowired
    private CauHinhDatPhong cauHinhDatPhong;

    @GetMapping("/dat-phong")
    public CauHinhDatPhongDTO layCauHinhDatPhong() {

        return new CauHinhDatPhongDTO(
                cauHinhDatPhong.getGioNhanPhong(),
                cauHinhDatPhong.getGioTraPhong()
        );
    }
}