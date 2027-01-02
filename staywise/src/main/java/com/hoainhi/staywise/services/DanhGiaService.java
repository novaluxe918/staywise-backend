package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.dtos.DanhGiaResponse;
import com.hoainhi.staywise.dtos.DanhGiaThongKeResponse;
import com.hoainhi.staywise.enums.TrangThaiDanhGia;

import java.util.List;

public interface DanhGiaService {
    DanhGiaResponse themDanhGiaTheoDatPhong(
            Long maDatPhong,
            DanhGiaDTO dto,
            String email
    );

    List<DanhGiaResponse> layDanhSachDanhGia(Long maHomeStay);

    List<DanhGiaResponse> layDanhGiaTheoHomeStay(Long maHomeStay, String email);

    Double tinhDiemTrungBinh(Long maHomeStay);

    Long demSoDanhGia(Long maHomeStay);

    DanhGiaThongKeResponse thongKeDanhGia(Long maHomeStay, String email);

    List<DanhGiaResponse> layTatCaDanhGia(TrangThaiDanhGia trangThai);

    DanhGiaResponse anDanhGia(Long maDanhGia);

    DanhGiaResponse hienThiDanhGia(Long maDanhGia);
}
