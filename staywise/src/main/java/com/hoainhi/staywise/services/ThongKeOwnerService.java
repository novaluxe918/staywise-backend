package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.ThongKeOwnerDTO;

public interface ThongKeOwnerService {
    ThongKeOwnerDTO getThongKeOwner(Long homeStayId, int nam, Long currentUserId);
    String phanTichDoanhThuBangAI(Long homeStayId, int nam, Long currentUserId);
}
