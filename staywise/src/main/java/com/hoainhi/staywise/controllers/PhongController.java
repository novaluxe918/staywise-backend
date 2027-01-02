package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.services.PhongService;
import com.hoainhi.staywise.services.serviceimpl.PhongServiceImpl;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/phong")
public class PhongController {
    @Autowired
    private PhongServiceImpl phongService;

    @GetMapping("/timKiem")
    public ResponseEntity<?> timKiem(
            @RequestParam(required = false) String tuKhoa,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "5") int kichThuoc,
            @RequestParam(required = false) Long maHomeStay
    ) {
        return ResponseEntity.ok(
                phongService.showAll(
                        tuKhoa,
                        trang,
                        kichThuoc,
                        maHomeStay
                )
        );
    }


    @GetMapping("/timKiemTheoNgay")
    public ResponseEntity<?> timKiemPhongTheoNgay(
            @RequestParam Long maHomeStay,
            @RequestParam LocalDate ngayNhanPhong,
            @RequestParam LocalDate ngayTraPhong,
            @RequestParam Integer nguoiLon,
            @RequestParam Integer treEm,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "5") int kichThuoc
    ) {
        try {
            Page<PhongDTO> ketQua = phongService.timKiemPhongTheoNgay(
                    maHomeStay,
                    ngayNhanPhong,
                    ngayTraPhong,
                    nguoiLon,
                    treEm,
                    trang,
                    kichThuoc
            );

            return ResponseEntity.ok(ketQua);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping(value = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> themPhong( @ModelAttribute PhongDTO dto){
        try {
            String message = phongService.savePhong(dto);
            return ResponseEntity.ok(message);

        } catch (ResponseStatusException e) {
            throw e;
        } catch (ConstraintViolationException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/xoa/{id}")
    public ResponseEntity<?> xoaPhong(@PathVariable Long id){
        try{
            phongService.xoa(id);
            return ResponseEntity.ok().body("Xoa phong thanh cong");

        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }


    }

    @GetMapping("/search/{maHomeStay}")
    public ResponseEntity<?> locPhongTheoHomeStay(
            @PathVariable Long maHomeStay,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "5") int kichThuoc
    ) {
        try {
            Page<PhongDTO> danhSachPhong = phongService.locPhongTheoHomeStay(maHomeStay, trang, kichThuoc);
            return ResponseEntity.ok(danhSachPhong);
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi lấy danh sách phòng: " + e.getMessage());
        }
    }

    @GetMapping("/search-gia/{maHomeStay}")
    public ResponseEntity<?> timPhongCoGia(
            @PathVariable Long maHomeStay,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkIn,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate checkOut,
            @RequestParam(defaultValue = "2") Integer nguoiLon,
            @RequestParam(defaultValue = "0") Integer treEm,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "5") int kichThuoc
    ) {
        try {
            Page<PhongDTO> ketQua = phongService.timPhongCoGia(
                    maHomeStay, checkIn, checkOut, nguoiLon, treEm, trang, kichThuoc
            );
            return ResponseEntity.ok(ketQua);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi tìm kiếm phòng: " + e.getMessage());
        }
    }




}
