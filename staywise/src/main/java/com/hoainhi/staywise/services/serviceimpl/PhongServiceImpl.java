package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.entities.GiaPhong;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.KhuyenMaiPhong;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.*;
import com.hoainhi.staywise.helpers.PhongHelper;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.services.PhongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

@Service
public class PhongServiceImpl implements PhongService {

    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private PhongHelper phongHelper;

    private NguoiDung layOwnerHienTai() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập");
        }
        return nguoiDungRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không tìm thấy người dùng"));
    }

    private void kiemTraQuyenHomeStay(HomeStay homeStay, NguoiDung owner) {
        if (homeStay == null || homeStay.getNguoiDung() == null
                || !Objects.equals(homeStay.getNguoiDung().getId(), owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền quản lý HomeStay này"
            );
        }
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PhongDTO> showAll(
            String tuKhoa,
            int trang,
            int kichThuoc,
            Long maHomeStay
    ) {
        Pageable pageable = PageRequest.of(trang, kichThuoc, Sort.by("id").descending());

        if (maHomeStay == null) {
            return Page.empty(pageable);
        }

        NguoiDung owner = layOwnerHienTai();
        HomeStay homeStay = homeStayRepository.findById(maHomeStay)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy homestay!"));
        kiemTraQuyenHomeStay(homeStay, owner);

        boolean coTuKhoa = tuKhoa != null && !tuKhoa.trim().isEmpty();

        Page<Phong> pagePhong = coTuKhoa
                ? phongRepository.findByHomeStay_IdAndTenPhongContainingIgnoreCaseAndTrangThaiPhongNot(
                maHomeStay,
                tuKhoa.trim(),
                TrangThaiPhong.DA_XOA,
                pageable
        )
                : phongRepository.findByHomeStay_IdAndTrangThaiPhongNot(
                maHomeStay,
                TrangThaiPhong.DA_XOA,
                pageable
        );

        return pagePhong.map(phongHelper::mapToPhongDTOCoBan);
    }

    @Override
    @Transactional
    public void xoa(Long id) {
        NguoiDung owner = layOwnerHienTai();
        Phong phong = phongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng!"));
        kiemTraQuyenHomeStay(phong.getHomeStay(), owner);
        phong.setTrangThaiPhong(TrangThaiPhong.DA_XOA);
        phongRepository.save(phong);
    }

    @Override
    @Transactional
    public String savePhong(PhongDTO dto) {
        NguoiDung owner = layOwnerHienTai();
        boolean themMoi = dto.getId() == null;
        phongHelper.validatePhongDTO(dto, themMoi);

        Phong phong = themMoi
                ? new Phong()
                : phongRepository.findById(dto.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng!"));

        if (themMoi) {
            HomeStay homeStay = homeStayRepository.findById(dto.getMaHomeStay())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy homestay!"));

            kiemTraQuyenHomeStay(homeStay, owner);

            if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.DA_DUYET) {
                throw new RuntimeException("HomeStay chưa được duyệt hoặc không còn hoạt động!");
            }

            phong.setHomeStay(homeStay);
            phong.setTrangThaiPhong(TrangThaiPhong.HOAT_DONG);
            phong.setNgayTao(LocalDateTime.now());
        } else {
            kiemTraQuyenHomeStay(phong.getHomeStay(), owner);
        }

        if (dto.getTenPhong() != null) phong.setTenPhong(dto.getTenPhong());
        if (dto.getMoTa() != null) phong.setMoTa(dto.getMoTa());
        if (dto.getDienTich() != null) phong.setDienTich(dto.getDienTich());
        if (dto.getLoaiPhong() != null) phong.setLoaiPhong(dto.getLoaiPhong());

        phong = phongRepository.saveAndFlush(phong);

        phongHelper.luuDanhSachGiuong(phong, dto.getDanhSachGiuong());
        phongHelper.luuTienIchPhong(phong, dto.getDanhSachMaTienIch());
        phongHelper.luuDanhSachSoNguoi(phong, dto.getDanhSachSoNguoi());

        return themMoi
                ? "Thêm thông tin phòng thành công!"
                : "Cập nhật thông tin phòng thành công!";
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PhongDTO> timKiemPhongTheoNgay(
            Long maHomeStay,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            Integer nguoiLon,
            Integer treEm,
            int trang,
            int kichThuoc
    ) {
        phongHelper.validateThamSoTimKiem(
                maHomeStay, ngayNhanPhong, ngayTraPhong, nguoiLon, treEm, trang, kichThuoc
        );

        LocalDateTime thoiGianNhanPhong = ngayNhanPhong.atStartOfDay();
        LocalDateTime thoiGianTraPhong = ngayTraPhong.atStartOfDay();
        Pageable pageable = PageRequest.of(trang, kichThuoc, Sort.by("id").descending());

        List<TrangThaiDatPhong> danhSachTrangThai = List.of(
                TrangThaiDatPhong.CHO_XAC_NHAN,
                TrangThaiDatPhong.DA_XAC_NHAN
        );

        Page<Phong> pagePhong = phongRepository.timKiemPhongTheoNgay(
                TrangThaiPhong.HOAT_DONG,
                maHomeStay,
                nguoiLon,
                treEm,
                TheLoaiNguoi.NGUOI_LON,
                TheLoaiNguoi.TRE_EM,
                thoiGianNhanPhong,
                thoiGianTraPhong,
                danhSachTrangThai,
                pageable
        );

        Map<Long, KhuyenMaiPhong> mapKhuyenMai = phongHelper.layMapKhuyenMaiTheoHomeStay(maHomeStay);

        return pagePhong.map(phong -> {
            PhongDTO dto = phongHelper.mapToPhongDTOCoBan(phong);
            phongHelper.ganThongTinGia(
                    dto,
                    phong,
                    ngayNhanPhong,
                    ngayTraPhong,
                    mapKhuyenMai.get(phong.getId())
            );
            return dto;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PhongDTO> locPhongTheoHomeStay(Long maHomeStay, int trang, int kichThuoc) {
        Pageable pageable = PageRequest.of(trang, kichThuoc, Sort.by("id").descending());
        Page<Phong> pagePhong = phongRepository.findDistinctByHomeStay_IdAndTrangThaiPhongNot(
                pageable,
                maHomeStay,
                TrangThaiPhong.DA_XOA
        );

        return pagePhong.map(phong -> {
            PhongDTO dto = phongHelper.mapToPhongDTOCoBan(phong);

            if (phong.getGiaPhongs() != null && !phong.getGiaPhongs().isEmpty()) {
                BigDecimal giaThamKhao = phong.getGiaPhongs().stream()
                        .filter(g -> g.getTrangThai() == TrangThai.DANG_HOAT_DONG && g.getGiaPhong() != null)
                        .map(GiaPhong::getGiaPhong)
                        .min(BigDecimal::compareTo)
                        .orElse(null);

                dto.setGiaTrungBinhMoiDem(giaThamKhao);
            }

            return dto;
        });
    }


    @Override
    @Transactional(readOnly = true)
    public Page<PhongDTO> timPhongCoGia(
            Long maHomeStay,
            LocalDate checkIn,
            LocalDate checkOut,
            Integer nguoiLon,
            Integer treEm,
            int trang,
            int kichThuoc
    ) {
        if (checkIn == null || checkOut == null) {
            throw new IllegalArgumentException("Vui lòng chọn ngày nhận và trả phòng!");
        }
        if (checkIn.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("Ngày nhận phòng không được ở quá khứ!");
        }
        if (!checkOut.isAfter(checkIn)) {
            throw new IllegalArgumentException("Ngày trả phòng phải sau ngày nhận phòng ít nhất 1 đêm!");
        }

        int soNguoiLon = (nguoiLon == null || nguoiLon < 1) ? 1 : nguoiLon;
        int soTreEm = (treEm == null || treEm < 0) ? 0 : treEm;

        LocalDateTime thoiGianNhanPhong = checkIn.atTime(23, 59, 59);
        LocalDateTime thoiGianDemCuoi = checkOut.minusDays(1).atStartOfDay();
        Pageable pageable = PageRequest.of(trang, kichThuoc, Sort.by("id").descending());

        Page<Phong> pagePhong = phongRepository.timPhongCoGiaTrongKhoangNgay(
                maHomeStay,
                TrangThaiPhong.HOAT_DONG,
                TrangThai.DANG_HOAT_DONG,
                thoiGianNhanPhong,
                thoiGianDemCuoi,
                soNguoiLon,
                soTreEm,
                TheLoaiNguoi.NGUOI_LON,
                TheLoaiNguoi.TRE_EM,
                pageable
        );

        Set<Long> maPhongDaDat = new HashSet<>(
                datPhongRepository.findMaPhongDaDatTrongKhoangNgay(
                        maHomeStay,
                        checkIn.atTime(14, 0),
                        checkOut.atTime(12, 0)
                )
        );

        Map<Long, KhuyenMaiPhong> mapKhuyenMai = phongHelper.layMapKhuyenMaiTheoHomeStay(maHomeStay);

        return pagePhong.map(phong -> {
            PhongDTO dto = phongHelper.mapToPhongDTOCoBan(phong);
            phongHelper.ganThongTinGia(
                    dto,
                    phong,
                    checkIn,
                    checkOut,
                    mapKhuyenMai.get(phong.getId())
            );
            dto.setConPhong(!maPhongDaDat.contains(phong.getId()));
            return dto;
        });
    }

}

