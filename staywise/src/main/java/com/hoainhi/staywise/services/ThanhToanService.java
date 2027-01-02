package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.LichSuThanhToanDTO;
import com.hoainhi.staywise.dtos.PayOSPaymentResponse;
import com.hoainhi.staywise.dtos.TaoLinkPayOSRequest;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;

import java.util.List;
import java.util.Map;

public interface ThanhToanService {
    List<LichSuThanhToanDTO> layLichSuThanhToanTheoHomeStay(
            Long homeStayId,
            Long ownerId,
            TrangThaiThanhToan trangThai
    );

    PayOSPaymentResponse taoHoacLayLinkPayOS(TaoLinkPayOSRequest request, String userEmail);

    PayOSPaymentResponse layTrangThaiThanhToan(Long maDatPhong, String userEmail);

    void xuLyWebhookPayOS(Map<String, Object> payload);
}
