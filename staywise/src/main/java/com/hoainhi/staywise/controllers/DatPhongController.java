package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.DatPhongDTORequest;
import com.hoainhi.staywise.dtos.DatPhongDTOResponse;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.services.serviceimpl.DatPhongServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dat-phong")
public class DatPhongController {
    @Autowired
    private DatPhongServiceImpl datPhongService;

    @GetMapping("/show-all")
    public ResponseEntity<Page<DatPhongDTOResponse>> showAll(
            @RequestParam(required = false) Long maHomeStay,
            @RequestParam(required = false) TrangThaiDatPhong trangThai,
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(
                datPhongService.showAll(maHomeStay, trangThai, tuKhoa, page, size)
        );
    }

    @PostMapping("/save")
    public ResponseEntity<?> taoDatPhong(@Valid @RequestBody DatPhongDTORequest request) {
        try {
            DatPhongDTOResponse response = datPhongService.taoDatPhong(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (org.springframework.web.server.ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi đặt phòng: " + e.getMessage());
        }
    }


    @PatchMapping("/xac-nhan/{maDatPhong}")
    public ResponseEntity<?> xacNhanDatPhong(@PathVariable Long maDatPhong) {
        try {
            DatPhongDTOResponse response = datPhongService.xacNhanDatPhong(maDatPhong);
            return ResponseEntity.ok(response);
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi xác nhận đơn: " + e.getMessage());
        }
    }

    @GetMapping("/homestay/{maHomeStay}")
    public ResponseEntity<List<DatPhongDTOResponse>> layDanhSachTheoHomeStay(
            @PathVariable Long maHomeStay,
            @RequestParam(required = false) TrangThaiDatPhong trangThai
    ) {
        return ResponseEntity.ok(datPhongService.layDanhSachTheoHomeStay(maHomeStay, trangThai));
    }

    @GetMapping("/nguoi-dung/{maNguoiDung}")
    public ResponseEntity<List<DatPhongDTOResponse>> layLichSuDatPhong(
            @PathVariable Long maNguoiDung,
            @RequestParam(required = false) TrangThaiDatPhong trangThai
    ) {
        return ResponseEntity.ok(datPhongService.layLichSuDatPhong(maNguoiDung, trangThai));
    }

    @org.springframework.security.access.prepost.PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @PutMapping("/xac-nhan-thanh-toan/{maDatPhong}")
    public ResponseEntity<?> xacNhanThanhToan(@PathVariable Long maDatPhong) {
        datPhongService.xacNhanThanhToan(maDatPhong);
        return ResponseEntity.ok(Map.of(
                "message", "Xác nhận thanh toán thành công!"
        ));
    }

    @PutMapping("/hoan-tat/{id}")
    public ResponseEntity<?> hoanTatDatPhong(@PathVariable("id") Long maDatPhong) {
        try {
            return ResponseEntity.ok(datPhongService.hoanTatDatPhong(maDatPhong));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi hoàn tất đơn đặt phòng: " + e.getMessage());
        }
    }

    @PutMapping("/huy/{id}")
    public ResponseEntity<?> huyDatPhong(
            @PathVariable("id") Long maDatPhong,
            @RequestParam(required = false) String lyDoHuy
    ) {
        try {
            return ResponseEntity.ok(datPhongService.huyDatPhong(maDatPhong, lyDoHuy));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi hủy đơn đặt phòng: " + e.getMessage());
        }
    }
    @PutMapping("/xac-nhan-hoan-tien/{id}")
    public ResponseEntity<?> xacNhanDaHoanTien(@PathVariable("id") Long maDatPhong) {
        try {
            return ResponseEntity.ok(datPhongService.xacNhanDaHoanTien(maDatPhong));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi xác nhận hoàn tiền: " + e.getMessage());
        }
    }




}
