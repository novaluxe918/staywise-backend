package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.*;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import org.springframework.data.domain.Page;

import java.util.List;

public interface DatPhongService {
    DatPhongDTOResponse taoDatPhong(DatPhongDTORequest request);
    DatPhongDTOResponse xacNhanDatPhong(Long maDatPhong);
    List<DatPhongDTOResponse> layDanhSachTheoHomeStay(Long maHomeStay, TrangThaiDatPhong trangThai);
    List<DatPhongDTOResponse> layLichSuDatPhong(Long maNguoiDung, TrangThaiDatPhong trangThai);
    Page<DatPhongDTOResponse> showAll(
            Long maHomeStay,
            TrangThaiDatPhong trangThai,
            String tuKhoa,
            int page,
            int size
    );
    void xacNhanThanhToan(Long maDatPhong);
    DatPhongDTOResponse hoanTatDatPhong(Long maDatPhong);
    DatPhongDTOResponse huyDatPhong(Long maDatPhong, HuyDatPhongDTO dto, String userEmail);
    DatPhongDTOResponse capNhatTaiKhoanHoanTien(Long maDatPhong, ThongTinHoanTienDTO dto, String userEmail);
    DatPhongDTOResponse xacNhanDaHoanTien(Long maDatPhong, XacNhanHoanTienDTO dto, String userEmail);
    List<YeuCauHoanTienResponse> layDanhSachHoanTienAdmin(TrangThaiThanhToan trangThai);
}
