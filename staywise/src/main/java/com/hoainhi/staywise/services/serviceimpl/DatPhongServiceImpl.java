package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.DatPhongDTO;
import com.hoainhi.staywise.dtos.SoNguoiDTO;
import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.entities.SoNguoiDat;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.reponsitories.SoNguoiDatRepository;
import com.hoainhi.staywise.services.DatPhongService;
import org.hibernate.annotations.Audited;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class DatPhongServiceImpl implements DatPhongService {
    @Audited
    private PhongRepository phongRepository;

    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private SoNguoiDatRepository soNguoiDatRepository;

    @Override
    public String taoDatPhong(DatPhongDTO dto, NguoiDung nguoiDung) {
        if (dto.getDanhSachMaPhong() == null || dto.getDanhSachMaPhong().isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất 1 phòng!");
        }

        for (Long maPhong : dto.getDanhSachMaPhong()) {
            Phong phong = phongRepository.findById(maPhong)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng ID: " + maPhong));
            DatPhong datPhong = new DatPhong();
            datPhong.setNguoiDung(nguoiDung);
            datPhong.setPhong(phong);
            datPhong.setNgayNhanPhong(dto.getNgayNhanPhong());
            datPhong.setNgayTraPhong(dto.getNgayTraPhong());
            datPhong.setNgayDat(LocalDateTime.now());
            datPhong.setTongTien(dto.getTongTien() != null ? dto.getTongTien() : BigDecimal.ZERO);
            datPhong.setGhiChu(dto.getGhiChu());
            datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.CHO_XAC_NHAN);

            datPhong = datPhongRepository.saveAndFlush(datPhong);

            // Lưu danh sách số người đặt (Người lớn / Trẻ em)
            if (dto.getDanhSachSoNguoi() != null) {
                for (SoNguoiDTO sn : dto.getDanhSachSoNguoi()) {
                    if (sn.getSoLuong() > 0) {
                        SoNguoiDat soNguoiDat = new SoNguoiDat();
                        soNguoiDat.setDatPhong(datPhong);
                        soNguoiDat.setTheLoaiNguoi(sn.getTheLoaiNguoi());
                        soNguoiDat.setSoLuong(sn.getSoLuong());
                        soNguoiDatRepository.save(soNguoiDat);
                    }
                }
            }
        }

        return "Đặt phòng thành công!";
    }
}
