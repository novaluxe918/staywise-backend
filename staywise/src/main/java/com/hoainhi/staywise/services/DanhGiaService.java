package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.response.DanhGiaResponse;
import com.hoainhi.staywise.response.DanhGiaThongKeResponse;

import java.util.List;

public interface DanhGiaService {
    DanhGiaResponse themDanhGia(
            Long maHomeStay,
            DanhGiaDTO dto,
            String email
    );

    DanhGiaResponse phanHoiDanhGia(
            Long maDanhGia,
            String phanHoi,
            String email
    );


    List<DanhGiaResponse> layDanhSachDanhGia(
            Long maHomeStay
    );
    List<DanhGiaResponse> layDanhGiaTheoHomeStay(
            Long maHomeStay,
            String email
    );

    Double tinhDiemTrungBinh(Long maHomeStay);

    Long demSoDanhGia(Long maHomeStay);

    DanhGiaThongKeResponse thongKeDanhGia(
            Long maHomeStay,
            String email
    );

    List<DanhGiaResponse> layTatCaDanhGia();


    DanhGiaResponse anDanhGia(Long maDanhGia);

    DanhGiaResponse hienThiDanhGia(Long maDanhGia);
}
