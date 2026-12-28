package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.ThongKeAdminDTO;

public interface ThongKeAdminService {
    ThongKeAdminDTO getThongKeAdmin(int nam);
    String phanTichThongKeBangAI(int nam);

}
