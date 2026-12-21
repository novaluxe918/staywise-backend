package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.DatPhongDTORequest;
import com.hoainhi.staywise.dtos.DatPhongDTOResponse;
import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.entities.SoNguoiDat;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.services.DatPhongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class DatPhongServiceImpl implements DatPhongService {
    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private PhongRepository phongRepository;

    @Override
    @Transactional
    public DatPhongDTOResponse taoDatPhong(DatPhongDTORequest request) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(request.getMaNguoiDung())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        Phong phong = phongRepository.findById(request.getMaPhong())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));

        if (!request.getNgayTraPhong().isAfter(request.getNgayNhanPhong())) {
            throw new IllegalArgumentException("Ngày trả phòng phải sau ngày nhận phòng");
        }

        DatPhong datPhong = new DatPhong();
        datPhong.setNguoiDung(nguoiDung);
        datPhong.setPhong(phong);
        datPhong.setNgayNhanPhong(request.getNgayNhanPhong());
        datPhong.setNgayTraPhong(request.getNgayTraPhong());
        datPhong.setNgayDat(LocalDateTime.now());
        datPhong.setNgayCapNhat(LocalDateTime.now());
        datPhong.setTongTien(request.getTongTien());
        datPhong.setGhiChu(request.getGhiChu());
        datPhong.setTheLoaiNguoi(request.getTheLoaiNguoi());
        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.CHO_XAC_NHAN);

        if (request.getSoNguoiDats() != null && !request.getSoNguoiDats().isEmpty()) {
            List<SoNguoiDat> danhSachSoNguoi = request.getSoNguoiDats().stream()
                    .filter(item -> item.getSoLuong() > 0)
                    .map(item -> {
                        SoNguoiDat snd = new SoNguoiDat();
                        snd.setDatPhong(datPhong); // Gán khóa ngoại maDatPhong
                        snd.setTheLoaiNguoi(item.getTheLoaiNguoi());
                        snd.setSoLuong(item.getSoLuong());
                        return snd;
                    })
                    .toList();

            datPhong.setSoNguoiDats(danhSachSoNguoi);
        }

        DatPhong saved = datPhongRepository.save(datPhong);

        return DatPhongDTOResponse.builder()
                .maDatPhong(saved.getId())
                .maNguoiDung(saved.getNguoiDung().getId())
                .maPhong(saved.getPhong().getId())
                .ngayNhanPhong(saved.getNgayNhanPhong())
                .ngayTraPhong(saved.getNgayTraPhong())
                .ngayDat(saved.getNgayDat())
                .tongTien(saved.getTongTien())
                .ghiChu(saved.getGhiChu())
                .trangThaiDatPhong(saved.getTrangThaiDatPhong())
                .message("Đặt phòng thành công! Vui lòng chờ chủ homestay xác nhận.")
                .build();
    }


    @Override
    public DatPhongDTOResponse xacNhanDatPhong(Long maDatPhong) {
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy đơn đặt phòng"));

        if (datPhong.getTrangThaiDatPhong() != TrangThaiDatPhong.CHO_XAC_NHAN) {
            throw new IllegalStateException("Chỉ có thể xác nhận đơn đang ở trạng thái chờ xác nhận");
        }

        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.DA_XAC_NHAN);
        datPhong.setNgayCapNhat(LocalDateTime.now());

        DatPhong updated = datPhongRepository.save(datPhong);

        return DatPhongDTOResponse.builder()
                .maDatPhong(updated.getId())
                .maNguoiDung(updated.getNguoiDung().getId())
                .maPhong(updated.getPhong().getId())
                .ngayNhanPhong(updated.getNgayNhanPhong())
                .ngayTraPhong(updated.getNgayTraPhong())
                .ngayDat(updated.getNgayDat())
                .tongTien(updated.getTongTien())
                .ghiChu(updated.getGhiChu())
                .trangThaiDatPhong(updated.getTrangThaiDatPhong())
                .message("Đã xác nhận đơn đặt phòng thành công.")
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatPhongDTOResponse> layDanhSachTheoHomeStay(Long maHomeStay, TrangThaiDatPhong trangThai) {
        List<DatPhong> danhSach = (trangThai != null)
                ? datPhongRepository.findByPhong_HomeStay_IdAndTrangThaiDatPhongOrderByNgayDatDesc(maHomeStay, trangThai)
                : datPhongRepository.findByPhong_HomeStay_IdOrderByNgayDatDesc(maHomeStay);

        return danhSach.stream().map(dp -> DatPhongDTOResponse.builder()
                .maDatPhong(dp.getId())
                .maNguoiDung(dp.getNguoiDung().getId())
                .maPhong(dp.getPhong().getId())
                .ngayNhanPhong(dp.getNgayNhanPhong())
                .ngayTraPhong(dp.getNgayTraPhong())
                .ngayDat(dp.getNgayDat())
                .tongTien(dp.getTongTien())
                .ghiChu(dp.getGhiChu())
                .trangThaiDatPhong(dp.getTrangThaiDatPhong())
                .build()
        ).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatPhongDTOResponse> layLichSuDatPhong(Long maNguoiDung, TrangThaiDatPhong trangThai) {
        List<DatPhong> danhSach = (trangThai != null)
                ? datPhongRepository.findByNguoiDung_IdAndTrangThaiDatPhongOrderByNgayDatDesc(maNguoiDung, trangThai)
                : datPhongRepository.findByNguoiDung_IdOrderByNgayDatDesc(maNguoiDung);

        return danhSach.stream()
                .map(dp -> DatPhongDTOResponse.builder()
                        .maDatPhong(dp.getId())
                        .maNguoiDung(dp.getNguoiDung().getId())
                        .maPhong(dp.getPhong().getId())
                        .tenPhong(dp.getPhong().getTenPhong())
                        .tenHomeStay(dp.getPhong().getHomeStay().getTenHomeStay())
                        .ngayNhanPhong(dp.getNgayNhanPhong())
                        .ngayTraPhong(dp.getNgayTraPhong())
                        .ngayDat(dp.getNgayDat())
                        .tongTien(dp.getTongTien())
                        .ghiChu(dp.getGhiChu())
                        .trangThaiDatPhong(dp.getTrangThaiDatPhong())
                        .build())
                .toList();

    }


}
