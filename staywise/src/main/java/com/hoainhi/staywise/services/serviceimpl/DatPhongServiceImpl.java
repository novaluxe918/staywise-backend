package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.config.CauHinhDatPhong;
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
    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private SoNguoiDatRepository soNguoiDatRepository;

    @Autowired
    private CauHinhDatPhong cauHinhDatPhong;

    @Override
    public String taoDatPhong(DatPhongDTO dto, NguoiDung nguoiDung) {
        if (dto.getDanhSachMaPhong() == null
                || dto.getDanhSachMaPhong().isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ít nhất 1 phòng!");
        }

        // 2. Kiểm tra ngày nhận và trả phòng
        if (dto.getNgayNhanPhong() == null
                || dto.getNgayTraPhong() == null) {
            throw new RuntimeException("Vui lòng chọn ngày nhận và trả phòng!");
        }

        if (!dto.getNgayTraPhong().isAfter(dto.getNgayNhanPhong())) {
            throw new RuntimeException("Ngày trả phòng phải sau ngày nhận phòng!");
        }

        // 3. Backend tự động ghép giờ cố định
        LocalDateTime thoiGianNhanPhong =
                dto.getNgayNhanPhong()
                        .atTime(cauHinhDatPhong.getGioNhanPhong());

        LocalDateTime thoiGianTraPhong =
                dto.getNgayTraPhong()
                        .atTime(cauHinhDatPhong.getGioTraPhong());

        // 4. Lặp qua danh sách phòng được chọn
        for (Long maPhong : dto.getDanhSachMaPhong()) {

            Phong phong = phongRepository.findById(maPhong)
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy phòng ID: " + maPhong));

            DatPhong datPhong = new DatPhong();

            datPhong.setNguoiDung(nguoiDung);
            datPhong.setPhong(phong);

            // Lưu ngày giờ do Backend quy định
            datPhong.setNgayNhanPhong(thoiGianNhanPhong);
            datPhong.setNgayTraPhong(thoiGianTraPhong);

            datPhong.setNgayDat(LocalDateTime.now());

            datPhong.setTongTien(
                    dto.getTongTien() != null
                            ? dto.getTongTien()
                            : BigDecimal.ZERO
            );

            datPhong.setGhiChu(dto.getGhiChu());

            datPhong.setTrangThaiDatPhong(
                    TrangThaiDatPhong.CHO_XAC_NHAN
            );

            datPhong = datPhongRepository.saveAndFlush(datPhong);

            // 5. Lưu danh sách số người đặt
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
