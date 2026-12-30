package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.LichSuThanhToanDTO;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.serviceimpl.ThanhToanServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/thanh-toan")
public class ThanhToanController {
    @Autowired
    private ThanhToanServiceImpl thanhToanService;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/owner/homestay/{homeStayId}/lich-su")
    public ResponseEntity<List<LichSuThanhToanDTO>> layLichSuThanhToanTheoHomeStay(
            @PathVariable Long homeStayId,
            @RequestParam(required = false) TrangThaiThanhToan trangThai,
            Authentication authentication
    ) {
        String email = authentication.getName();
        NguoiDung owner = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        return ResponseEntity.ok(
                thanhToanService.layLichSuThanhToanTheoHomeStay(homeStayId, owner.getId(), trangThai)
        );
    }


}
