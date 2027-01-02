package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.HomeStayUuDaiDTO;
import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.dtos.UuDaiClientDTO;
import com.hoainhi.staywise.services.serviceimpl.KhuyenMaiPhongServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/khuyen-mai")
public class KhuyenMaiPhongController {

    @Autowired
    private KhuyenMaiPhongServiceImpl khuyenMaiPhongService;

    @PreAuthorize("hasRole('OWNER')")
    @PostMapping("/save")
    public String saveKhuyenMai(@Valid @RequestBody KhuyenMaiPhongDTO khuyenMaiPhongDTO,
                                @RequestParam Long maHomeStay){
       return khuyenMaiPhongService.saveKhuyenMai(khuyenMaiPhongDTO, maHomeStay);

    }

    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
    @GetMapping("/homestay/{maHomeStay}")
    public Page<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(
            @PathVariable Long maHomeStay, @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "5") int kichThuoc) {

        Pageable pageable = PageRequest.of(trang, kichThuoc);

        return khuyenMaiPhongService.getKhuyenMaiByHomeStay(
                maHomeStay,
                pageable
        );
    }

    @PreAuthorize("hasRole('OWNER')")
    @DeleteMapping("/xoa/{id}")
    public ResponseEntity<?> xoaKhuyenMai(@PathVariable Long id){
        try{
            khuyenMaiPhongService.xoa(id);
            return ResponseEntity.ok().body("Xoa thanh cong");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/uu-dai")
    public ResponseEntity<Page<UuDaiClientDTO>> getDanhSachUuDaiClient(
            @PageableDefault(
                    page = 0,
                    size = 12,
                    sort = "ngayBatDau",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        Page<UuDaiClientDTO> result =
                khuyenMaiPhongService.getDanhSachUuDaiClient(pageable);

        return ResponseEntity.ok(result);
    }

    @GetMapping("/homestay-uu-dai")
    public ResponseEntity<Page<HomeStayUuDaiDTO>> getDanhSachHomeStayUuDai(
            @PageableDefault(
                    page = 0,
                    size = 12,
                    sort = "id",
                    direction = Sort.Direction.DESC
            ) Pageable pageable
    ) {
        return ResponseEntity.ok(
                khuyenMaiPhongService.getDanhSachHomeStayUuDai(pageable)
        );
    }
}
