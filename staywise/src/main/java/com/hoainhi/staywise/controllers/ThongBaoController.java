package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.ThongBaoDTO;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.serviceimpl.ThongBaoServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/thong-bao")
public class ThongBaoController {
    @Autowired
    private ThongBaoServiceImpl thongBaoService;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @GetMapping("/danh-sach")
    public ResponseEntity<List<ThongBaoDTO>> layDanhSachThongBao() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Long nguoiDungId = nguoiDungRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng"))
                .getId();

        return ResponseEntity.ok(
                thongBaoService.layDanhSachThongBao(nguoiDungId)
        );
    }

    @GetMapping("/chua-doc")
    public ResponseEntity<Long> demThongBaoChuaDoc() {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Long nguoiDungId = nguoiDungRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng"))
                .getId();

        return ResponseEntity.ok(
                thongBaoService.demThongBaoChuaDoc(nguoiDungId)
        );
    }

    @PatchMapping("/da-doc/{id}")
    public ResponseEntity<String> danhDauDaDoc(
            @PathVariable Long id) {

        String email = SecurityContextHolder.getContext()
                .getAuthentication().getName();

        Long nguoiDungId = nguoiDungRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng"))
                .getId();

        thongBaoService.danhDauDaDoc(id, nguoiDungId);

        return ResponseEntity.ok("Đánh dấu thông báo đã đọc thành công");
    }

}
