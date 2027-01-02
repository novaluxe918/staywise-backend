package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.LichSuThanhToanDTO;
import com.hoainhi.staywise.dtos.PayOSPaymentResponse;
import com.hoainhi.staywise.dtos.TaoLinkPayOSRequest;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.ThanhToanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/thanh-toan")
@RequiredArgsConstructor
public class ThanhToanController {

    private final ThanhToanService thanhToanService;
    private final NguoiDungRepository nguoiDungRepository;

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

    @PostMapping("/payos/tao-link")
    public ResponseEntity<?> taoLinkPayOS(
            @RequestBody TaoLinkPayOSRequest request,
            Authentication authentication
    ) {
        try {
            PayOSPaymentResponse response = thanhToanService.taoHoacLayLinkPayOS(request, authentication.getName());
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() != null ? e.getReason() : "Lỗi thanh toán"));
        } catch (Exception e) {
            log.error("Lỗi tạo link payOS", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage() != null ? e.getMessage() : "Không thể tạo link thanh toán payOS"));
        }
    }

    @GetMapping("/payos/trang-thai/{maDatPhong}")
    public ResponseEntity<?> layTrangThaiThanhToan(
            @PathVariable Long maDatPhong,
            Authentication authentication
    ) {
        try {
            return ResponseEntity.ok(thanhToanService.layTrangThaiThanhToan(maDatPhong, authentication.getName()));
        } catch (ResponseStatusException e) {
            return ResponseEntity.status(e.getStatusCode()).body(Map.of("message", e.getReason() != null ? e.getReason() : "Lỗi lấy trạng thái"));
        } catch (Exception e) {
            log.error("Lỗi lấy trạng thái thanh toán payOS", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("message", e.getMessage() != null ? e.getMessage() : "Lỗi lấy trạng thái thanh toán"));
        }
    }

    @PostMapping("/payos-webhook")
    public ResponseEntity<Map<String, Object>> xuLyWebhookPayOS(@RequestBody Map<String, Object> payload) {
        try {
            thanhToanService.xuLyWebhookPayOS(payload);
            return ResponseEntity.ok(Map.of(
                    "error", 0,
                    "message", "ok"
            ));
        } catch (IllegalArgumentException e) {
            log.warn("Webhook payOS bị từ chối: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of(
                    "error", -1,
                    "message", e.getMessage()
            ));
        } catch (Exception e) {
            log.error("Lỗi xử lý webhook payOS", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "error", -1,
                    "message", "Internal server error"
            ));
        }
    }
}
