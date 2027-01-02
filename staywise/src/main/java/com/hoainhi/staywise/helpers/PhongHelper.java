package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.ChiTietGiuongDTO;
import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.dtos.SoNguoiDTO;
import com.hoainhi.staywise.dtos.TienIchDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.LoaiGiam;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import com.hoainhi.staywise.reponsitories.*;
import com.hoainhi.staywise.validations.CapNhat;
import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class PhongHelper {

    @Autowired
    private Validator validator;

    @Autowired
    private TienIchPhongRepository tienIchPhongRepository;

    @Autowired
    private TienIchRepository tienIchRepository;

    @Autowired
    private LoaiGiuongRepository loaiGiuongRepository;

    @Autowired
    private SoNguoiRepository soNguoiRepository;

    @Autowired
    private GiaPhongRepository giaPhongRepository;

    @Autowired
    private KhuyenMaiPhongRepository khuyenMaiPhongRepository;

    // ================= 1. NHÓM HÀM MAP DTO & TÍNH GIÁ =================

    public PhongDTO mapToPhongDTOCoBan(Phong phong) {
        PhongDTO dto = new PhongDTO();
        dto.setId(phong.getId());
        dto.setMaHomeStay(phong.getHomeStay() != null ? phong.getHomeStay().getId() : null);
        dto.setTenPhong(phong.getTenPhong());
        dto.setMoTa(phong.getMoTa());
        dto.setDienTich(phong.getDienTich());
        dto.setLoaiPhong(phong.getLoaiPhong());
        dto.setTrangThaiPhong(phong.getTrangThaiPhong());

        dto.setDanhSachGiuong(
                phong.getChiTietGiuongs().stream()
                        .map(chiTiet -> {
                            ChiTietGiuongDTO giuongDTO = new ChiTietGiuongDTO();
                            giuongDTO.setMaLoaiGiuong(chiTiet.getLoaiGiuong().getId());
                            giuongDTO.setTenGiuong(chiTiet.getLoaiGiuong().getTenGiuong());
                            giuongDTO.setSoLuong(chiTiet.getSoLuong());
                            return giuongDTO;
                        })
                        .toList()
        );

        dto.setDanhSachSoNguoi(
                phong.getSoNguois().stream()
                        .map(soNguoi -> {
                            SoNguoiDTO soNguoiDTO = new SoNguoiDTO();
                            soNguoiDTO.setId(soNguoi.getId());
                            soNguoiDTO.setSoLuong(soNguoi.getSoLuong());
                            soNguoiDTO.setTheLoaiNguoi(soNguoi.getTheLoaiNguoi());
                            return soNguoiDTO;
                        })
                        .toList()
        );

        List<TienIchDTO> danhSachTienIch = phong.getTienIchPhongs().stream()
                .filter(tip -> tip.getTienIch() != null)
                .map(tip -> {
                    TienIchDTO tienIchDTO = new TienIchDTO();
                    tienIchDTO.setId(tip.getTienIch().getId());
                    tienIchDTO.setTenTienIch(tip.getTienIch().getTenTienIch());
                    return tienIchDTO;
                })
                .toList();

        dto.setDanhSachTienIch(danhSachTienIch);
        dto.setDanhSachMaTienIch(danhSachTienIch.stream().map(TienIchDTO::getId).toList());

        return dto;
    }

    public Map<Long, KhuyenMaiPhong> layMapKhuyenMaiTheoHomeStay(Long maHomeStay) {
        LocalDateTime now = LocalDateTime.now();
        return khuyenMaiPhongRepository
                .findByPhong_HomeStay_Id(maHomeStay)
                .stream()
                .filter(km -> km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.DANG_HOAT_DONG
                        && !km.getNgayBatDau().isAfter(now)
                        && km.getNgayKetThuc().isAfter(now))
                .collect(Collectors.toMap(
                        km -> km.getPhong().getId(),
                        km -> km,
                        (km1, km2) -> km1
                ));
    }

    public void ganThongTinGia(
            PhongDTO dto,
            Phong phong,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            KhuyenMaiPhong km
    ) {
        int soDem = (int) ChronoUnit.DAYS.between(ngayNhanPhong, ngayTraPhong);
        LocalDate ngayCuoiCung = ngayTraPhong.minusDays(1);

        List<GiaPhong> danhSachGia = giaPhongRepository.findGiaPhongTheoNgay(
                phong.getId(),
                TrangThai.DANG_HOAT_DONG,
                ngayNhanPhong,
                ngayCuoiCung
        );

        BigDecimal tongTienGoc = BigDecimal.ZERO;
        BigDecimal tongTienSauGiam = BigDecimal.ZERO;

        for (int i = 0; i < soDem; i++) {
            LocalDate ngayCanTinh = ngayNhanPhong.plusDays(i);

            GiaPhong giaApDung = danhSachGia.stream()
                    .filter(gia ->
                            !gia.getNgayBatDau().toLocalDate().isAfter(ngayCanTinh)
                                    && !gia.getNgayKetThuc().toLocalDate().isBefore(ngayCanTinh)
                    )
                    .findFirst()
                    .orElse(null);

            if (giaApDung == null) {
                dto.setTongTien(null);
                dto.setGiaTrungBinhMoiDem(null);
                dto.setTongTienGoc(null);
                dto.setGiaGocTrungBinhMoiDem(null);
                return;
            }

            BigDecimal giaDemGoc = giaApDung.getGiaPhong();
            BigDecimal giaDemSauGiam = tinhGiaSauKhuyenMai(giaDemGoc, km);

            tongTienGoc = tongTienGoc.add(giaDemGoc);
            tongTienSauGiam = tongTienSauGiam.add(giaDemSauGiam);
        }

        boolean coGiamGia = km != null && tongTienSauGiam.compareTo(tongTienGoc) < 0;

        dto.setTongTien(tongTienSauGiam);
        dto.setGiaTrungBinhMoiDem(
                tongTienSauGiam.divide(BigDecimal.valueOf(soDem), 0, RoundingMode.HALF_UP)
        );

        if (coGiamGia) {
            dto.setTongTienGoc(tongTienGoc);
            dto.setGiaGocTrungBinhMoiDem(
                    tongTienGoc.divide(BigDecimal.valueOf(soDem), 0, RoundingMode.HALF_UP)
            );
        } else {
            dto.setTongTienGoc(null);
            dto.setGiaGocTrungBinhMoiDem(null);
        }
    }

    private BigDecimal tinhGiaSauKhuyenMai(BigDecimal giaGoc, KhuyenMaiPhong km) {
        if (km == null || giaGoc == null) return giaGoc;
        BigDecimal giaSauGiam = (km.getLoaiGiam() == LoaiGiam.PHAN_TRAM)
                ? giaGoc.multiply(new BigDecimal("100").subtract(km.getGiaTriGiam()))
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP)
                : giaGoc.subtract(km.getGiaTriGiam());
        return giaSauGiam.max(BigDecimal.ZERO);
    }

    // ================= 2. NHÓM HÀM VALIDATE & ĐỒNG BỘ DỮ LIỆU =================

    public void validatePhongDTO(PhongDTO dto, boolean themMoi) {
        Set<ConstraintViolation<PhongDTO>> violations = themMoi
                ? validator.validate(dto, Default.class, ThemMoi.class)
                : validator.validate(dto, Default.class, CapNhat.class);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw new ConstraintViolationException(message, violations);
        }
    }

    public void validateThamSoTimKiem(
            Long maHomeStay,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            Integer nguoiLon,
            Integer treEm,
            int trang,
            int kichThuoc
    ) {
        if (maHomeStay == null) {
            throw new RuntimeException("Vui lòng chọn Homestay!");
        }
        if (ngayNhanPhong == null || ngayTraPhong == null) {
            throw new RuntimeException("Vui lòng chọn ngày nhận và ngày trả phòng!");
        }
        if (!ngayTraPhong.isAfter(ngayNhanPhong)) {
            throw new RuntimeException("Ngày trả phòng phải sau ngày nhận phòng!");
        }
        if (nguoiLon == null || nguoiLon < 1) {
            throw new RuntimeException("Số người lớn phải ít nhất là 1!");
        }
        if (treEm == null || treEm < 0) {
            throw new RuntimeException("Số trẻ em không hợp lệ!");
        }
        if (trang < 0 || kichThuoc < 1) {
            throw new RuntimeException("Thông tin phân trang không hợp lệ!");
        }
    }

    public void luuDanhSachGiuong(Phong phong, List<ChiTietGiuongDTO> danhSachGiuong) {
        if (danhSachGiuong == null) return;

        if (phong.getChiTietGiuongs() == null) {
            phong.setChiTietGiuongs(new ArrayList<>());
        }
        phong.getChiTietGiuongs().clear();

        for (ChiTietGiuongDTO item : danhSachGiuong) {
            LoaiGiuong loaiGiuong = loaiGiuongRepository.findById(item.getMaLoaiGiuong())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy loại giường!"));

            ChiTietGiuong chiTiet = new ChiTietGiuong();
            chiTiet.setPhong(phong);
            chiTiet.setLoaiGiuong(loaiGiuong);
            chiTiet.setSoLuong(item.getSoLuong());
            phong.getChiTietGiuongs().add(chiTiet);
        }
    }

    public void luuTienIchPhong(Phong phong, List<Long> danhSachMaTienIch) {
        if (danhSachMaTienIch == null) return;

        tienIchPhongRepository.deleteByPhong_Id(phong.getId());

        List<Long> ids = danhSachMaTienIch.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (ids.isEmpty()) return;

        List<TienIch> danhSachTienIch = tienIchRepository.findAllById(ids);
        if (danhSachTienIch.size() != ids.size()) {
            throw new RuntimeException("Có tiện ích không tồn tại!");
        }

        List<TienIchPhong> danhSachLuu = danhSachTienIch.stream()
                .map(tienIch -> {
                    TienIchPhong item = new TienIchPhong();
                    item.setPhong(phong);
                    item.setTienIch(tienIch);
                    return item;
                })
                .toList();

        tienIchPhongRepository.saveAll(danhSachLuu);
    }

    public void luuDanhSachSoNguoi(Phong phong, List<SoNguoiDTO> danhSachSoNguoi) {
        if (danhSachSoNguoi == null) return;

        soNguoiRepository.deleteAll(soNguoiRepository.findByPhong_Id(phong.getId()));

        List<SoNguoi> danhSachLuu = new ArrayList<>();
        for (SoNguoiDTO item : danhSachSoNguoi) {
            SoNguoi soNguoi = new SoNguoi();
            soNguoi.setPhong(phong);
            soNguoi.setSoLuong(item.getSoLuong());
            soNguoi.setTheLoaiNguoi(item.getTheLoaiNguoi());
            danhSachLuu.add(soNguoi);
        }

        soNguoiRepository.saveAll(danhSachLuu);
    }
}