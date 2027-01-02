package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.HinhAnhHomeStayDTO;
import com.hoainhi.staywise.dtos.HomeStayDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.*;
import com.hoainhi.staywise.reponsitories.*;
import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Component
public class HomeStayHelper {

    @Autowired
    private Validator validator;

    @Autowired
    private TienIchRepository tienIchRepository;

    @Autowired
    private DichVuRepository dichVuRepository;

    @Autowired
    private TienIchHomeStayRepository tienIchHomeStayRepository;

    @Autowired
    private HomeStayDichVuRepository homeStayDichVuRepository;

    @Autowired
    private GiaPhongRepository giaPhongRepository;

    @Autowired
    private KhuyenMaiPhongRepository khuyenMaiPhongRepository;

    private record ThongTinGiaHomeStay(
            BigDecimal giaThapNhat,
            BigDecimal giaGoc,
            BigDecimal phanTramTietKiem
    ) {}


    public Page<HomeStayDTO> mapPageHomeStayToDTO(Page<HomeStay> page) {
        Map<Long, ThongTinGiaHomeStay> mapGia = layMapThongTinGiaHomeStay(page.getContent());
        return page.map(hs -> chuyenHomeStaySangDTO(hs, mapGia.get(hs.getId())));
    }

    public List<HomeStayDTO> mapListHomeStayToDTO(List<HomeStay> list) {
        Map<Long, ThongTinGiaHomeStay> mapGia = layMapThongTinGiaHomeStay(list);
        return list.stream()
                .map(hs -> chuyenHomeStaySangDTO(hs, mapGia.get(hs.getId())))
                .toList();
    }

    public HomeStayDTO chuyenMotHomeStaySangDTO(HomeStay homeStay) {
        Map<Long, ThongTinGiaHomeStay> mapGia = layMapThongTinGiaHomeStay(List.of(homeStay));
        return chuyenHomeStaySangDTO(homeStay, mapGia.get(homeStay.getId()));
    }

    private HomeStayDTO chuyenHomeStaySangDTO(HomeStay homeStay, ThongTinGiaHomeStay thongTinGia) {
        HomeStayDTO dto = new HomeStayDTO();
        dto.setId(homeStay.getId());
        dto.setTenHomeStay(homeStay.getTenHomeStay());
        dto.setMoTa(homeStay.getMoTa());
        dto.setEmail(homeStay.getEmail());
        dto.setSoDienThoai(homeStay.getSoDienThoai());
        dto.setDiaChi(homeStay.getDiaChi());
        dto.setTinhThanh(homeStay.getTinhThanh());
        dto.setPhuongXa(homeStay.getPhuongXa());
        dto.setTrangThaiHomeStay(homeStay.getTrangThaiHomeStay());

        if (homeStay.getTheLoaiHomeStay() != null) {
            dto.setTenTheLoaiHomeStay(homeStay.getTheLoaiHomeStay().getLabel());
        }
        if (homeStay.getNguoiDung() != null) {
            dto.setTenChuHomeStay(homeStay.getNguoiDung().getHoTen());
        }
        if (thongTinGia != null) {
            dto.setGiaThapNhat(thongTinGia.giaThapNhat());
            dto.setGiaGoc(thongTinGia.giaGoc());
            dto.setPhanTramTietKiem(thongTinGia.phanTramTietKiem());
        }

        dto.setDanhSachHinhAnh(
                homeStay.getHomeStays().stream().map(anh -> {
                    HinhAnhHomeStayDTO anhDTO = new HinhAnhHomeStayDTO();
                    anhDTO.setId(anh.getId());
                    anhDTO.setDuongDan(anh.getDuongDan());
                    anhDTO.setLaAnhDaiDien(anh.isLaAnhDaiDien());
                    return anhDTO;
                }).toList()
        );

        dto.setTienIchHienThi(
                homeStay.getTienIchHomeStays().stream()
                        .filter(item -> item.getTienIch() != null)
                        .map(item -> item.getTienIch().getTenTienIch())
                        .toList()
        );

        dto.setDichVuHienThi(
                homeStay.getHomeStayDichVus().stream()
                        .filter(item -> item.getDichVu() != null)
                        .map(item -> item.getDichVu().getTenDichVu())
                        .toList()
        );

        return dto;
    }


    private Map<Long, ThongTinGiaHomeStay> layMapThongTinGiaHomeStay(List<HomeStay> danhSachHomeStay) {
        if (danhSachHomeStay == null || danhSachHomeStay.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, KhuyenMaiPhong> mapKhuyenMai = khuyenMaiPhongRepository
                .findAllUuDaiHomestay(
                        TrangThaiKhuyenMai.DANG_HOAT_DONG,
                        LocalDateTime.now(),
                        TrangThaiPhong.HOAT_DONG,
                        TrangThaiHomeStay.DA_DUYET
                )
                .stream()
                .collect(Collectors.toMap(
                        km -> km.getPhong().getId(),
                        km -> km,
                        (km1, km2) -> km1
                ));

        List<Long> allPhongIds = danhSachHomeStay.stream()
                .filter(hs -> hs.getPhongs() != null)
                .flatMap(hs -> hs.getPhongs().stream())
                .filter(p -> p.getTrangThaiPhong() == TrangThaiPhong.HOAT_DONG)
                .map(Phong::getId)
                .toList();

        if (allPhongIds.isEmpty()) {
            return Collections.emptyMap();
        }

        Map<Long, BigDecimal> mapGiaGocPhong = giaPhongRepository
                .findGiaPhongHienHanhTheoDanhSachPhong(allPhongIds, TrangThai.DANG_HOAT_DONG, LocalDate.now())
                .stream()
                .filter(gp -> gp.getGiaPhong() != null)
                .collect(Collectors.toMap(
                        gp -> gp.getPhong().getId(),
                        GiaPhong::getGiaPhong,
                        (giaMoi, giaCu) -> giaMoi
                ));

        Map<Long, ThongTinGiaHomeStay> ketQua = new HashMap<>();

        for (HomeStay hs : danhSachHomeStay) {
            if (hs.getPhongs() == null) continue;
            ThongTinGiaHomeStay giaTotNhat = null;

            for (Phong phong : hs.getPhongs()) {
                if (phong.getTrangThaiPhong() != TrangThaiPhong.HOAT_DONG) continue;

                BigDecimal giaGoc = mapGiaGocPhong.get(phong.getId());
                if (giaGoc == null) continue;

                KhuyenMaiPhong km = mapKhuyenMai.get(phong.getId());
                BigDecimal giaThucTe = tinhGiaSauKhuyenMai(giaGoc, km);

                if (giaTotNhat == null || giaThucTe.compareTo(giaTotNhat.giaThapNhat()) < 0) {
                    boolean coGiamGia = km != null && giaThucTe.compareTo(giaGoc) < 0;
                    BigDecimal phanTram = (coGiamGia && giaGoc.compareTo(BigDecimal.ZERO) > 0)
                            ? giaGoc.subtract(giaThucTe)
                            .multiply(BigDecimal.valueOf(100))
                            .divide(giaGoc, 0, RoundingMode.HALF_UP)
                            : null;

                    giaTotNhat = new ThongTinGiaHomeStay(
                            giaThucTe,
                            coGiamGia ? giaGoc : null,
                            phanTram
                    );
                }
            }

            if (giaTotNhat != null) {
                ketQua.put(hs.getId(), giaTotNhat);
            }
        }

        return ketQua;
    }

    private BigDecimal tinhGiaSauKhuyenMai(BigDecimal giaGoc, KhuyenMaiPhong km) {
        if (km == null || giaGoc == null) return giaGoc;
        BigDecimal giaSauGiam = (km.getLoaiGiam() == LoaiGiam.PHAN_TRAM)
                ? giaGoc.multiply(new BigDecimal("100").subtract(km.getGiaTriGiam()))
                .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP)
                : giaGoc.subtract(km.getGiaTriGiam());
        return giaSauGiam.max(BigDecimal.ZERO);
    }


    public HomeStay taoMoiHomeStay(HomeStayDTO dto, NguoiDung chuHomeStay) {
        Set<ConstraintViolation<HomeStayDTO>> violations =
                validator.validate(dto, Default.class, ThemMoi.class);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
        HomeStay homeStay = new HomeStay();
        BeanUtils.copyProperties(dto, homeStay);
        homeStay.setNguoiDung(chuHomeStay);
        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.CHO_DUYET);
        homeStay.setNgayDangKy(LocalDate.now());
        return homeStay;
    }

    public void capNhatThongTinCoBan(HomeStay homeStay, HomeStayDTO dto, Long maChuHomeStay) {
        if (!homeStay.getNguoiDung().getId().equals(maChuHomeStay)) {
            throw new RuntimeException("Bạn không có quyền cập nhật HomeStay này!");
        }
        Optional.ofNullable(dto.getTenHomeStay()).ifPresent(homeStay::setTenHomeStay);
        Optional.ofNullable(dto.getMoTa()).ifPresent(homeStay::setMoTa);
        Optional.ofNullable(dto.getPhuongXa()).ifPresent(homeStay::setPhuongXa);
        Optional.ofNullable(dto.getTinhThanh()).ifPresent(homeStay::setTinhThanh);
        Optional.ofNullable(dto.getEmail()).ifPresent(homeStay::setEmail);
        Optional.ofNullable(dto.getDiaChi()).ifPresent(homeStay::setDiaChi);
        Optional.ofNullable(dto.getSoDienThoai()).ifPresent(homeStay::setSoDienThoai);
    }

    public void capNhatTienIch(HomeStayDTO dto, HomeStay homeStay, boolean isCreate) {
        if (!isCreate && !Boolean.TRUE.equals(dto.getCapNhatTienIchHS())) return;
        tienIchHomeStayRepository.deleteByHomeStay_Id(homeStay.getId());

        List<Long> ids = dto.getDanhSachTienIchHS();
        if (ids == null || ids.isEmpty()) return;

        List<TienIch> tienIchList = tienIchRepository.findAllById(ids);
        if (tienIchList.size() != ids.size()) {
            throw new RuntimeException("Một hoặc nhiều tiện ích không tồn tại!");
        }
        tienIchHomeStayRepository.saveAll(tienIchList.stream().map(ti -> {
            TienIchHomeStay entity = new TienIchHomeStay();
            entity.setHomeStay(homeStay);
            entity.setTienIch(ti);
            return entity;
        }).toList());
    }

    public void capNhatDichVu(HomeStayDTO dto, HomeStay homeStay, boolean isCreate) {
        if (!isCreate && !Boolean.TRUE.equals(dto.getCapNhatDichVuHS())) return;
        homeStayDichVuRepository.deleteByHomeStay_Id(homeStay.getId());

        List<Long> ids = dto.getDanhSachDichVuHS();
        if (ids == null || ids.isEmpty()) return;

        List<DichVu> dichVuList = dichVuRepository.findAllById(ids);
        if (dichVuList.size() != ids.size()) {
            throw new RuntimeException("Một hoặc nhiều dịch vụ không tồn tại!");
        }
        homeStayDichVuRepository.saveAll(dichVuList.stream().map(dv -> {
            HomeStayDichVu entity = new HomeStayDichVu();
            entity.setHomeStay(homeStay);
            entity.setDichVu(dv);
            return entity;
        }).toList());
    }
}