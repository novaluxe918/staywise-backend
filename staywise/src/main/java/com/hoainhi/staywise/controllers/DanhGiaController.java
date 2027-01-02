package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.dtos.DanhGiaResponse;
import com.hoainhi.staywise.dtos.DanhGiaThongKeResponse;
import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import com.hoainhi.staywise.services.DanhGiaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/danh-gia")
@RequiredArgsConstructor
public class DanhGiaController {

    private final DanhGiaService danhGiaService;

    // Khách hàng đánh giá theo đơn đặt phòng đã HOAN_TAT
    @PostMapping("/dat-phong/{maDatPhong}")
    public ResponseEntity<DanhGiaResponse> themDanhGiaTheoDatPhong(
            @PathVariable Long maDatPhong,
            @Valid @RequestBody DanhGiaDTO dto,
            Authentication authentication
    ) {
        DanhGiaResponse result = danhGiaService.themDanhGiaTheoDatPhong(
                maDatPhong,
                dto,
                authentication.getName()
        );
        return ResponseEntity.ok(result);
    }

    // Public: xem đánh giá đang HIEN_THI của HomeStay
    @GetMapping("/homestay/{maHomeStay}")
    public ResponseEntity<List<DanhGiaResponse>> layDanhSachDanhGia(
            @PathVariable Long maHomeStay
    ) {
        return ResponseEntity.ok(danhGiaService.layDanhSachDanhGia(maHomeStay));
    }

    // Public: tổng quan điểm trung bình & số lượng đánh giá đang HIEN_THI
    @GetMapping("/homestay/{maHomeStay}/tong-quan")
    public ResponseEntity<Map<String, Object>> layTongQuanDanhGia(
            @PathVariable Long maHomeStay
    ) {
        Map<String, Object> result = new HashMap<>();
        result.put("diemTrungBinh", danhGiaService.tinhDiemTrungBinh(maHomeStay));
        result.put("tongDanhGia", danhGiaService.demSoDanhGia(maHomeStay));
        return ResponseEntity.ok(result);
    }

    // Owner: xem đánh giá của HomeStay mình quản lý
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/chu-home-stay/homestay/{maHomeStay}")
    public ResponseEntity<List<DanhGiaResponse>> layDanhGiaTheoHomeStay(
            @PathVariable Long maHomeStay,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                danhGiaService.layDanhGiaTheoHomeStay(maHomeStay, authentication.getName())
        );
    }

    // Owner: thống kê số sao của HomeStay mình quản lý
    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/chu-home-stay/homestay/thong-ke/{maHomeStay}")
    public ResponseEntity<DanhGiaThongKeResponse> thongKeDanhGia(
            @PathVariable Long maHomeStay,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                danhGiaService.thongKeDanhGia(maHomeStay, authentication.getName())
        );
    }

    // Admin: xem toàn bộ đánh giá để kiểm duyệt
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @GetMapping
    public ResponseEntity<List<DanhGiaResponse>> layTatCaDanhGia(
            @RequestParam(required = false) TrangThaiDanhGia trangThai
    ) {
        return ResponseEntity.ok(danhGiaService.layTatCaDanhGia(trangThai));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @PutMapping("/an/{maDanhGia}")
    public ResponseEntity<DanhGiaResponse> anDanhGia(@PathVariable Long maDanhGia) {
        return ResponseEntity.ok(danhGiaService.anDanhGia(maDanhGia));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @PutMapping("/hien-thi/{maDanhGia}")
    public ResponseEntity<DanhGiaResponse> hienThiDanhGia(@PathVariable Long maDanhGia) {
        return ResponseEntity.ok(danhGiaService.hienThiDanhGia(maDanhGia));
    }
}
