package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.LichSuThanhToanDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import com.hoainhi.staywise.services.ThanhToanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ThanhToanServiceImpl implements ThanhToanService {
    @Autowired
    private ThanhToanRepository thanhToanRepository;

    @Override
    public List<LichSuThanhToanDTO> layLichSuThanhToanTheoHomeStay(Long homeStayId, Long ownerId, TrangThaiThanhToan trangThai) {
        List<ThanhToan> danhSach = thanhToanRepository
                .findLichSuThanhToanByHomeStay(homeStayId, ownerId, trangThai);

        return danhSach.stream().map(tt -> {
            DatPhong dp = tt.getDatPhong();
            Phong phong = dp.getPhong();
            HomeStay homeStay = phong.getHomeStay();
            NguoiDung khach = dp.getNguoiDung();

            return LichSuThanhToanDTO.builder()
                    .maThanhToan(tt.getId())
                    .maDatPhong(dp.getId())
                    .maGiaoDich(tt.getMaGiaoDich())
                    .phuongThuc(tt.getPhuongThuc())
                    .soTien(tt.getSoTien())
                    .ngayThanhToan(tt.getNgayThanhToan())
                    .trangThaiThanhToan(tt.getTrangThaiThanhToan())
                    .maHomeStay(homeStay.getId())
                    .tenHomeStay(homeStay.getTenHomeStay())
                    .maPhong(phong.getId())
                    .tenPhong(phong.getTenPhong())
                    .tenKhachHang(khach.getHoTen())
                    .ngayNhanPhong(dp.getNgayNhanPhong())
                    .ngayTraPhong(dp.getNgayTraPhong())
                    .ngayDat(dp.getNgayDat())
                    .build();
        }).toList();
    }


}
