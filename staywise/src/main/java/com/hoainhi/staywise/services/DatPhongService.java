package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.DatPhongDTORequest;
import com.hoainhi.staywise.dtos.DatPhongDTOResponse;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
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
    DatPhongDTOResponse huyDatPhong(Long maDatPhong, String lyDoHuy);
    DatPhongDTOResponse xacNhanDaHoanTien(Long maDatPhong);


}
