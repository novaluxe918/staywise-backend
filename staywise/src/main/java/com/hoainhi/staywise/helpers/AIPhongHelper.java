package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.AIPhongUngVien;
import com.hoainhi.staywise.dtos.ChiTietGiaPhongAI;
import com.hoainhi.staywise.dtos.PhongDeXuatAI;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.*;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.GiaPhongRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;

@Component
public class AIPhongHelper {

    private final DatPhongRepository datPhongRepository;
    private final GiaPhongRepository giaPhongRepository;

    @Value("${staywise.booking.gio-nhan-phong:14:00}")
    private String gioNhanPhong;

    @Value("${staywise.booking.gio-tra-phong:12:00}")
    private String gioTraPhong;

    public AIPhongHelper(
            DatPhongRepository datPhongRepository,
            GiaPhongRepository giaPhongRepository
    ) {
        this.datPhongRepository = datPhongRepository;
        this.giaPhongRepository = giaPhongRepository;
    }

    // 1. Tạo thông tin phòng ứng viên
    public AIPhongUngVien taoPhongUngVien(Phong phong) {

        AIPhongUngVien ungVien = new AIPhongUngVien();

        ungVien.setPhong(phong);

        int sucChuaNguoiLon = 0;
        int sucChuaTreEm = 0;

        if (phong.getSoNguois() != null) {
            for (SoNguoi soNguoi : phong.getSoNguois()) {

                if (soNguoi.getTheLoaiNguoi() == TheLoaiNguoi.NGUOI_LON) {
                    sucChuaNguoiLon += soNguoi.getSoLuong();
                }

                if (soNguoi.getTheLoaiNguoi() == TheLoaiNguoi.TRE_EM) {
                    sucChuaTreEm += soNguoi.getSoLuong();
                }
            }
        }

        ungVien.setSucChuaNguoiLon(sucChuaNguoiLon);
        ungVien.setSucChuaTreEm(sucChuaTreEm);

        return ungVien;
    }

    public List<AIPhongUngVien> kiemTraLichDatVaGia(
            List<AIPhongUngVien> danhSachPhong,
            LocalDate ngayNhan,
            LocalDate ngayTra
    ) {

        if (danhSachPhong == null || danhSachPhong.isEmpty()) {
            return new ArrayList<>();
        }

        LocalDateTime thoiGianNhan =
                ngayNhan.atTime(LocalTime.parse(gioNhanPhong));

        LocalDateTime thoiGianTra =
                ngayTra.atTime(LocalTime.parse(gioTraPhong));

        List<Long> danhSachMaPhong = danhSachPhong.stream()
                .map(p -> p.getPhong().getId())
                .toList();

        List<DatPhong> danhSachDatPhong =
                datPhongRepository.findDatPhongTrungLich(
                        danhSachMaPhong,
                        thoiGianNhan,
                        thoiGianTra,
                        List.of(
                                TrangThaiDatPhong.CHO_XAC_NHAN,
                                TrangThaiDatPhong.DA_XAC_NHAN
                        )
                );

        Set<Long> phongDaDat = new HashSet<>();

        for (DatPhong datPhong : danhSachDatPhong) {
            phongDaDat.add(datPhong.getPhong().getId());
        }

        List<AIPhongUngVien> phongConTrong = danhSachPhong.stream()
                .filter(p -> !phongDaDat.contains(p.getPhong().getId()))
                .toList();

        if (phongConTrong.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> maPhongConTrong = phongConTrong.stream()
                .map(p -> p.getPhong().getId())
                .toList();

        List<GiaPhong> danhSachGia =
                giaPhongRepository.findGiaPhongTheoDanhSachPhong(
                        maPhongConTrong,
                        TrangThai.DANG_HOAT_DONG,
                        ngayNhan,
                        ngayTra.minusDays(1)
                );

        Map<Long, List<GiaPhong>> giaTheoPhong = new HashMap<>();

        for (GiaPhong gia : danhSachGia) {
            Long maPhong = gia.getPhong().getId();

            giaTheoPhong
                    .computeIfAbsent(maPhong, k -> new ArrayList<>())
                    .add(gia);
        }

        List<AIPhongUngVien> ketQua = new ArrayList<>();

        for (AIPhongUngVien phong : phongConTrong) {

            List<GiaPhong> giaCuaPhong =
                    giaTheoPhong.getOrDefault(
                            phong.getPhong().getId(),
                            Collections.emptyList()
                    );

            tinhGiaPhong(
                    phong,
                    giaCuaPhong,
                    ngayNhan,
                    ngayTra
            );

            // Chỉ giữ phòng có đủ giá cho tất cả các đêm
            if (phong.getTongTien() != null) {
                ketQua.add(phong);
            }
        }

        return ketQua;
    }

    public void tinhGiaPhong(
            AIPhongUngVien phong,
            List<GiaPhong> danhSachGia,
            LocalDate ngayNhan,
            LocalDate ngayTra
    ) {

        BigDecimal tongTien = BigDecimal.ZERO;

        Map<LocalDate, BigDecimal> giaTheoNgay = new HashMap<>();

        List<ChiTietGiaPhongAI> chiTietGia = new ArrayList<>();

        for (LocalDate ngay = ngayNhan;
             ngay.isBefore(ngayTra);
             ngay = ngay.plusDays(1)) {

            LocalDate ngayCanTinh = ngay;

            Optional<GiaPhong> giaApDung = danhSachGia.stream()
                    .filter(gia ->
                            gia.getNgayBatDau() != null
                                    && gia.getNgayKetThuc() != null
                                    && gia.getGiaPhong() != null
                                    && !gia.getNgayBatDau().toLocalDate()
                                    .isAfter(ngayCanTinh)
                                    && !gia.getNgayKetThuc().toLocalDate()
                                    .isBefore(ngayCanTinh)
                    )
                    .max(
                            Comparator.comparing(GiaPhong::getNgayBatDau)
                                    .thenComparing(GiaPhong::getId)
                    );

            // Thiếu giá một đêm thì loại phòng
            if (giaApDung.isEmpty()) {
                phong.setTongTien(null);
                return;
            }

            BigDecimal gia = giaApDung.get().getGiaPhong();

            tongTien = tongTien.add(gia);
            giaTheoNgay.put(ngayCanTinh, gia);

            ChiTietGiaPhongAI chiTiet = new ChiTietGiaPhongAI();
            chiTiet.setNgay(ngayCanTinh);
            chiTiet.setGiaPhong(gia);

            chiTietGia.add(chiTiet);
        }

        phong.setTongTien(tongTien);
        phong.setGiaTheoNgay(giaTheoNgay);
        phong.setChiTietGia(chiTietGia);
    }


    public PhongDeXuatAI chuyenSangDTO(AIPhongUngVien ungVien) {

        Phong phong = ungVien.getPhong();

        PhongDeXuatAI dto = new PhongDeXuatAI();

        dto.setMaPhong(phong.getId());
        dto.setTenPhong(phong.getTenPhong());
        dto.setLoaiPhong(phong.getLoaiPhong().name());

        dto.setSucChuaNguoiLon(ungVien.getSucChuaNguoiLon());
        dto.setSucChuaTreEm(ungVien.getSucChuaTreEm());

        dto.setTongTien(ungVien.getTongTien());
        dto.setChiTietGia(ungVien.getChiTietGia());

        return dto;
    }


    public List<AIPhongUngVien> layGiaPhongHienTai(
            List<AIPhongUngVien> danhSachPhong
    ) {

        if (danhSachPhong == null || danhSachPhong.isEmpty()) {
            return new ArrayList<>();
        }

        LocalDate ngayHienTai = LocalDate.now();

        List<Long> danhSachMaPhong = danhSachPhong.stream()
                .map(p -> p.getPhong().getId())
                .toList();

        List<GiaPhong> danhSachGia =
                giaPhongRepository.findGiaPhongHienHanhTheoDanhSachPhong(
                        danhSachMaPhong,
                        TrangThai.DANG_HOAT_DONG,
                        ngayHienTai
                );


        Map<Long, List<GiaPhong>> giaTheoPhong = new HashMap<>();

        for (GiaPhong gia : danhSachGia) {
            Long maPhong = gia.getPhong().getId();

            giaTheoPhong
                    .computeIfAbsent(maPhong, k -> new ArrayList<>())
                    .add(gia);
        }

        List<AIPhongUngVien> ketQua = new ArrayList<>();

        for (AIPhongUngVien ungVien : danhSachPhong) {

            Long maPhong = ungVien.getPhong().getId();

            List<GiaPhong> danhSachGiaCuaPhong =
                    giaTheoPhong.getOrDefault(
                            maPhong,
                            Collections.emptyList()
                    );


            Optional<GiaPhong> giaApDung = danhSachGiaCuaPhong.stream()
                    .filter(gia -> gia.getGiaPhong() != null)
                    .max(
                            Comparator.comparing(GiaPhong::getNgayBatDau)
                                    .thenComparing(GiaPhong::getId)
                    );


            if (giaApDung.isEmpty()) {
                continue;
            }

            BigDecimal gia = giaApDung.get().getGiaPhong();


            Map<LocalDate, BigDecimal> giaTheoNgay = new HashMap<>();
            giaTheoNgay.put(ngayHienTai, gia);

            ungVien.setGiaTheoNgay(giaTheoNgay);

            ungVien.setTongTien(gia);

            ChiTietGiaPhongAI chiTiet = new ChiTietGiaPhongAI();
            chiTiet.setNgay(ngayHienTai);
            chiTiet.setGiaPhong(gia);

            ungVien.setChiTietGia(List.of(chiTiet));

            ketQua.add(ungVien);
        }

        return ketQua;
    }

}