package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.ThongKeOwnerDTO;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.serviceimpl.ThongKeOwnerServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.util.Map;

@RestController
@RequestMapping("/owner/thong-ke")
@PreAuthorize("hasRole('OWNER')")
public class OwnerThongKeController {

    @Autowired
     private ThongKeOwnerServiceImpl thongKeOwnerService;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @GetMapping("/doanh-thu")
    public ResponseEntity<ThongKeOwnerDTO> getThongKeOwner(
            @RequestParam Long homeStayId,
            @RequestParam(required = false) Integer nam,
            Authentication authentication
    ) {
        String email = authentication.getName();
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        int namTruyVan = (nam != null) ? nam : Year.now().getValue();
        return ResponseEntity.ok(
                thongKeOwnerService.getThongKeOwner(homeStayId, namTruyVan, nguoiDung.getId())
        );
    }

    @GetMapping("/ai-phan-tich")
    public ResponseEntity<?> phanTichBangAI(
            @RequestParam Long homeStayId,
            @RequestParam(required = false) Integer nam,
            Authentication authentication
    ) {
        String email = authentication.getName();
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        int namTruyVan = (nam != null) ? nam : Year.now().getValue();
        String ketQua = thongKeOwnerService.phanTichDoanhThuBangAI(
                homeStayId, namTruyVan, nguoiDung.getId()
        );
        return ResponseEntity.ok(Map.of("noiDung", ketQua));
    }

}
