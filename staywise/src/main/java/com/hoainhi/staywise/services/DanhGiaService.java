package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.response.DanhGiaResponse;

import java.util.List;

public interface DanhGiaService {
    DanhGiaResponse themDanhGia(
            Long maHomeStay,
            DanhGiaDTO dto,
            String email
    );

    List<DanhGiaResponse> layDanhSachDanhGia(
            Long maHomeStay
    );

    Double tinhDiemTrungBinh(Long maHomeStay);

    Long demSoDanhGia(Long maHomeStay);
}
