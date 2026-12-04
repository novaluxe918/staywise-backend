package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.services.serviceimpl.KhuyenMaiPhongServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/khuyen-mai")
public class KhuyenMaiPhongController {

    @Autowired
    private KhuyenMaiPhongServiceImpl khuyenMaiPhongService;

    @PostMapping("/save")
    public String saveKhuyenMai(@Valid @RequestBody KhuyenMaiPhongDTO khuyenMaiPhongDTO,
                                @RequestParam Long maHomeStay){
       return khuyenMaiPhongService.saveKhuyenMai(khuyenMaiPhongDTO, maHomeStay);

    }

    @GetMapping("/homestay/{maHomeStay}")
    public List<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(
            @PathVariable Long maHomeStay) {

        return khuyenMaiPhongService.getKhuyenMaiByHomeStay(maHomeStay);
    }
}
