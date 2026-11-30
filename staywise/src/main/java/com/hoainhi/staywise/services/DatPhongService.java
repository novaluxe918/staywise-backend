package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.DatPhongDTO;
import com.hoainhi.staywise.entities.NguoiDung;

public interface DatPhongService {
    String taoDatPhong(DatPhongDTO dto, NguoiDung nguoiDung);
}
