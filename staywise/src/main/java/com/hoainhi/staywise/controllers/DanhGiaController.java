package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.response.DanhGiaResponse;
import com.hoainhi.staywise.response.DanhGiaThongKeResponse;
import com.hoainhi.staywise.services.serviceimpl.DanhGiaServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/danh-gia")
public class DanhGiaController {
    @Autowired
    private DanhGiaServiceImpl danhGiaService;

    @PostMapping("/{maHomeStay}")
    public ResponseEntity<?> themDanhGia(  @PathVariable Long maHomeStay,
                                           @Valid @RequestBody DanhGiaDTO dto,
                                           Authentication authentication){
        String email = authentication.getName();

        DanhGiaResponse result =
                danhGiaService.themDanhGia(
                        maHomeStay,
                        dto,
                        email
                );

        return ResponseEntity.ok(result);
    }

    @GetMapping("/homestay/{maHomeStay}")
    public ResponseEntity<List<DanhGiaResponse>>
    layDanhSachDanhGia(
            @PathVariable Long maHomeStay) {

        return ResponseEntity.ok(
                danhGiaService.layDanhSachDanhGia(maHomeStay)
        );
    }

    // Xem tổng quan đánh giá
    @GetMapping("/homestay/{maHomeStay}/tong-quan")
    public ResponseEntity<Map<String, Object>>
    layTongQuanDanhGia(
            @PathVariable Long maHomeStay) {

        Map<String, Object> result = new HashMap<>();

        result.put(
                "diemTrungBinh",
                danhGiaService.tinhDiemTrungBinh(maHomeStay)
        );

        result.put(
                "tongDanhGia",
                danhGiaService.demSoDanhGia(maHomeStay)
        );

        return ResponseEntity.ok(result);
    }

    @GetMapping("/chu-home-stay/homestay/{maHomeStay}")
    public ResponseEntity<List<DanhGiaResponse>> layDanhGiaTheoHomeStay(
            @PathVariable Long maHomeStay,
            Authentication authentication
    ) {
        String email = authentication.getName();

        List<DanhGiaResponse> danhSach =
                danhGiaService.layDanhGiaTheoHomeStay(
                        maHomeStay,
                        email
                );

        return ResponseEntity.ok(danhSach);
    }

    @PostMapping("/phan-hoi/{maDanhGia}")
    public ResponseEntity<DanhGiaResponse> phanHoiDanhGia(
            @PathVariable Long maDanhGia,
            @RequestBody Map<String, String> request,
            Authentication authentication
    ) {
        String email = authentication.getName();

        String phanHoi = request.get("phanHoi");

        DanhGiaResponse response =
                danhGiaService.phanHoiDanhGia(
                        maDanhGia,
                        phanHoi,
                        email
                );

        return ResponseEntity.ok(response);
    }


    @GetMapping("/chu-home-stay/homestay/thong-ke/{maHomeStay}")
    public ResponseEntity<DanhGiaThongKeResponse> thongKeDanhGia(
            @PathVariable Long maHomeStay,
            Authentication authentication
    ) {
        String email = authentication.getName();

        DanhGiaThongKeResponse response =
                danhGiaService.thongKeDanhGia(maHomeStay, email);

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<DanhGiaResponse>> layTatCaDanhGia() {

        return ResponseEntity.ok(
                danhGiaService.layTatCaDanhGia()
        );
    }

    @PutMapping("/an/{maDanhGia}")
    public ResponseEntity<DanhGiaResponse> anDanhGia(
            @PathVariable Long maDanhGia
    ) {

        return ResponseEntity.ok(
                danhGiaService.anDanhGia(maDanhGia)
        );
    }

    @PutMapping("/hien-thi/{maDanhGia}")
    public ResponseEntity<DanhGiaResponse> hienThiDanhGia(
            @PathVariable Long maDanhGia
    ) {

        return ResponseEntity.ok(
                danhGiaService.hienThiDanhGia(maDanhGia)
        );
    }

}
