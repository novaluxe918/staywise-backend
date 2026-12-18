package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.ChiTietGiuongDTO;
import com.hoainhi.staywise.dtos.HomeStayDTO;
import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public interface PhongService {

    Page<PhongDTO> showAll(String tuKhoa, int trang, int kichThuoc,  Long maHomeStay);
    void xoa(Long id);

    String savePhong(PhongDTO phongDTO);

    Page<PhongDTO> timKiemPhongTheoNgay(
            Long maHomeStay,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            Integer nguoiLon,
            Integer treEm,
            int trang,
            int kichThuoc
    );

    Page<PhongDTO> locPhongTheoHomeStay(Long maHomeStay, int trang, int kichThuoc);
    Page<PhongDTO> timPhongCoGia(
            Long maHomeStay,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer nguoiLon,
            Integer treEm,
            int trang,
            int kichThuoc
    );


}
