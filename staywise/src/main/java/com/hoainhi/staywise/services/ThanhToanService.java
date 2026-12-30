package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.LichSuThanhToanDTO;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;

import java.util.List;

public interface ThanhToanService {
    List<LichSuThanhToanDTO> layLichSuThanhToanTheoHomeStay(
            Long homeStayId,
            Long ownerId,
            TrangThaiThanhToan trangThai
    );



}
