package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.*;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.services.DatPhongService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/dat-phong")
public class DatPhongController {
    @Autowired
    private DatPhongService datPhongService;

    @PreAuthorize("hasRole('OWNER')")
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
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi đặt phòng: " + e.getMessage());
        }
    }

    @PreAuthorize("hasRole('OWNER')")
    @PatchMapping("/xac-nhan/{maDatPhong}")
    public ResponseEntity<?> xacNhanDatPhong(@PathVariable Long maDatPhong) {
        try {
            DatPhongDTOResponse response = datPhongService.xacNhanDatPhong(maDatPhong);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(e.getReason());
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi xác nhận đơn: " + e.getMessage());
        }
    }

    @PreAuthorize("hasAnyRole('OWNER', 'ADMIN')")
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

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/xac-nhan-thanh-toan/{maDatPhong}")
    public ResponseEntity<?> xacNhanThanhToan(@PathVariable Long maDatPhong) {
        datPhongService.xacNhanThanhToan(maDatPhong);
        return ResponseEntity.ok(Map.of("message", "Xác nhận thanh toán thành công!"));
    }

    @PreAuthorize("hasRole('OWNER')")
    @PutMapping("/hoan-tat/{id}")
    public ResponseEntity<?> hoanTatDatPhong(@PathVariable("id") Long maDatPhong) {
        return ResponseEntity.ok(datPhongService.hoanTatDatPhong(maDatPhong));
    }

    @PutMapping("/huy/{id}")
    public ResponseEntity<?> huyDatPhong(
            @PathVariable("id") Long maDatPhong,
            @RequestParam(required = false) String lyDoHuy,
            @Valid @RequestBody(required = false) HuyDatPhongDTO dto,
            Authentication authentication
    ) {
        HuyDatPhongDTO payload = dto != null ? dto : new HuyDatPhongDTO();
        if ((payload.getLyDoHuy() == null || payload.getLyDoHuy().isBlank()) && lyDoHuy != null) {
            payload.setLyDoHuy(lyDoHuy);
        }
        return ResponseEntity.ok(
                datPhongService.huyDatPhong(maDatPhong, payload, authentication.getName())
        );
    }

    @PutMapping("/cap-nhat-tk-hoan-tien/{id}")
    public ResponseEntity<?> capNhatTaiKhoanHoanTien(
            @PathVariable("id") Long maDatPhong,
            @Valid @RequestBody ThongTinHoanTienDTO dto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                datPhongService.capNhatTaiKhoanHoanTien(maDatPhong, dto, authentication.getName())
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/xac-nhan-hoan-tien/{id}")
    public ResponseEntity<?> xacNhanDaHoanTien(
            @PathVariable("id") Long maDatPhong,
            @Valid @RequestBody(required = false) XacNhanHoanTienDTO dto,
            Authentication authentication
    ) {
        return ResponseEntity.ok(
                datPhongService.xacNhanDaHoanTien(maDatPhong, dto, authentication.getName())
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/admin/hoan-tien")
    public ResponseEntity<List<YeuCauHoanTienResponse>> layDanhSachHoanTienAdmin(
            @RequestParam(required = false) TrangThaiThanhToan trangThai
    ) {
        return ResponseEntity.ok(datPhongService.layDanhSachHoanTienAdmin(trangThai));
    }
}
