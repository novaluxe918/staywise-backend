package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.HomeStayUuDaiDTO;
import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.dtos.UuDaiClientDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.LoaiGiam;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class KhuyenMaiPhongHelper {

    @Autowired
    private KhuyenMaiPhongRepository khuyenMaiPhongRepository;

    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private GiaPhongRepository giaPhongRepository;

    @Autowired
    private HinhAnhHomeStayRepository hinhAnhHomeStayRepository;

    public NguoiDung getAuthenticatedManager() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("Vui lòng đăng nhập!");
        }

        NguoiDung user = nguoiDungRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));

        if (user.getVaiTro() != VaiTro.SUPER_ADMIN
                && user.getVaiTro() != VaiTro.ADMIN
                && user.getVaiTro() != VaiTro.OWNER) {
            throw new RuntimeException("Bạn không có quyền thực hiện thao tác này!");
        }

        return user;
    }

    public NguoiDung getAuthenticatedAdmin() {
        NguoiDung user = getAuthenticatedManager();
        if (user.getVaiTro() != VaiTro.SUPER_ADMIN && user.getVaiTro() != VaiTro.ADMIN) {
            throw new RuntimeException("Chỉ ADMIN mới có quyền thực hiện thao tác này!");
        }
        return user;
    }

    public Phong validateAndGetPhong(Long maPhong, Long maHomeStay, NguoiDung user) {
        if (maHomeStay == null) {
            throw new RuntimeException("Vui lòng chọn HomeStay!");
        }
        if (maPhong == null) {
            throw new RuntimeException("Vui lòng chọn phòng áp dụng!");
        }

        Phong phong = phongRepository.findById(maPhong)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng!"));

        if (!phong.getHomeStay().getId().equals(maHomeStay)) {
            throw new RuntimeException("Phòng không thuộc HomeStay đang chọn!");
        }

        if (user.getVaiTro() == VaiTro.OWNER
                && !phong.getHomeStay().getNguoiDung().getId().equals(user.getId())) {
            throw new RuntimeException("Bạn không có quyền quản lý phòng này!");
        }
        return phong;
    }

    public void validateKhuyenMaiInput(KhuyenMaiPhongDTO dto) {
        if (dto.getTenKhuyenMai() == null || dto.getTenKhuyenMai().trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập tên chương trình giảm giá!");
        }
        if (dto.getNgayBatDau() == null || dto.getNgayKetThuc() == null) {
            throw new RuntimeException("Vui lòng chọn thời gian giảm giá!");
        }
        if (!dto.getNgayBatDau().isBefore(dto.getNgayKetThuc())) {
            throw new RuntimeException("Ngày bắt đầu phải trước ngày kết thúc!");
        }
        if (dto.getLoaiGiam() == null) {
            throw new RuntimeException("Vui lòng chọn loại giảm giá!");
        }
        if (dto.getGiaTriGiam() == null || dto.getGiaTriGiam().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Giá trị giảm phải lớn hơn 0!");
        }
        if (dto.getLoaiGiam() == LoaiGiam.PHAN_TRAM
                && dto.getGiaTriGiam().compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("Phần trăm giảm không được vượt quá 100%!");
        }
    }

    public KhuyenMaiPhong createNewKhuyenMai(NguoiDung nguoiDung) {
        KhuyenMaiPhong km = new KhuyenMaiPhong();
        km.setNguoiTao(nguoiDung);
        return km;
    }

    public KhuyenMaiPhong getAndValidateExistingKhuyenMai(Long id, Long maHomeStay) {
        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.DA_XOA) {
            throw new RuntimeException("Khuyến mãi đã bị xóa!");
        }
        if (!km.getPhong().getHomeStay().getId().equals(maHomeStay)) {
            throw new RuntimeException("Khuyến mãi không thuộc HomeStay đang chọn!");
        }
        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.BI_KHOA) {
            throw new RuntimeException("Khuyến mãi đã bị ADMIN khóa, bạn không thể chỉnh sửa!");
        }
        return km;
    }

    public TrangThaiKhuyenMai xacDinhTrangThaiSauKhiLuu(KhuyenMaiPhongDTO dto, KhuyenMaiPhong km, boolean isUpdate) {
        if (!isUpdate) {
            return dto.getNgayKetThuc().isAfter(LocalDateTime.now())
                    ? TrangThaiKhuyenMai.DANG_HOAT_DONG
                    : TrangThaiKhuyenMai.HET_HAN;
        }
        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.KHONG_HOAT_DONG) {
            return TrangThaiKhuyenMai.KHONG_HOAT_DONG;
        }
        return dto.getNgayKetThuc().isAfter(LocalDateTime.now())
                ? TrangThaiKhuyenMai.DANG_HOAT_DONG
                : TrangThaiKhuyenMai.HET_HAN;
    }

    public void validateNoOverlap(Long phongId, KhuyenMaiPhongDTO dto, Long excludeId) {
        Long idToExclude = (excludeId != null) ? excludeId : -1L;

        boolean biTrung = khuyenMaiPhongRepository
                .existsByPhong_IdAndIdNotAndTrangThaiKhuyenMaiAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(
                        phongId,
                        idToExclude,
                        TrangThaiKhuyenMai.DANG_HOAT_DONG,
                        dto.getNgayKetThuc(),
                        dto.getNgayBatDau()
                );

        if (biTrung) {
            throw new RuntimeException("Phòng đã có chương trình giảm giá trong khoảng thời gian này!");
        }
    }

    // ================= 3. TÍNH GIÁ, TRA CỨU PHỤ & MAP DTO =================

    public BigDecimal tinhGiaSauGiam(BigDecimal giaGoc, LoaiGiam loaiGiam, BigDecimal giaTriGiam) {
        BigDecimal giaSauGiam;
        if (loaiGiam == LoaiGiam.PHAN_TRAM) {
            BigDecimal phanTramConLai = new BigDecimal("100").subtract(giaTriGiam);
            giaSauGiam = giaGoc
                    .multiply(phanTramConLai)
                    .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
        } else {
            giaSauGiam = giaGoc.subtract(giaTriGiam);
        }
        return giaSauGiam.max(BigDecimal.ZERO);
    }

    public KhuyenMaiPhongDTO mapToKhuyenMaiDTO(KhuyenMaiPhong km) {
        KhuyenMaiPhongDTO dto = new KhuyenMaiPhongDTO();
        dto.setId(km.getId());
        dto.setMaPhong(km.getPhong().getId());
        dto.setTenPhong(km.getPhong().getTenPhong());
        dto.setTenKhuyenMai(km.getTenKhuyenMai());
        dto.setLoaiGiam(km.getLoaiGiam());
        dto.setGiaTriGiam(km.getGiaTriGiam());
        dto.setNgayBatDau(km.getNgayBatDau());
        dto.setNgayKetThuc(km.getNgayKetThuc());
        dto.setTrangThaiKhuyenMai(km.getTrangThaiKhuyenMai());
        dto.setLyDoKiemDuyet(km.getLyDoKiemDuyet());
        dto.setNgayKiemDuyet(km.getNgayKiemDuyet());

        if (km.getNguoiKiemDuyet() != null) {
            dto.setMaNguoiKiemDuyet(km.getNguoiKiemDuyet().getId());
            dto.setTenNguoiKiemDuyet(km.getNguoiKiemDuyet().getHoTen());
        }
        return dto;
    }

    public UuDaiClientDTO mapToUuDaiClientDTO(KhuyenMaiPhong km, BigDecimal giaGoc, String anhDaiDien) {
        Phong phong = km.getPhong();
        Long maHomeStay = phong.getHomeStay().getId();

        UuDaiClientDTO dto = new UuDaiClientDTO();
        dto.setId(km.getId());
        dto.setTenKhuyenMai(km.getTenKhuyenMai());
        dto.setMaPhong(phong.getId());
        dto.setTenPhong(phong.getTenPhong());
        dto.setMaHomeStay(maHomeStay);
        dto.setTenHomeStay(phong.getHomeStay().getTenHomeStay());
        dto.setAnhDaiDienHomeStay(anhDaiDien);
        dto.setLoaiGiam(km.getLoaiGiam());
        dto.setGiaTriGiam(km.getGiaTriGiam());
        dto.setNgayBatDau(km.getNgayBatDau());
        dto.setNgayKetThuc(km.getNgayKetThuc());

        if (giaGoc != null) {
            dto.setGiaGoc(giaGoc);
            dto.setGiaSauGiam(tinhGiaSauGiam(giaGoc, km.getLoaiGiam(), km.getGiaTriGiam()));
        }
        return dto;
    }

    public HomeStayUuDaiDTO mapToHomeStayUuDaiDTO(KhuyenMaiPhong km, BigDecimal giaGoc) {
        Phong phong = km.getPhong();
        BigDecimal giaSauGiam = tinhGiaSauGiam(giaGoc, km.getLoaiGiam(), km.getGiaTriGiam());

        BigDecimal phanTramTietKiem = (giaGoc.compareTo(BigDecimal.ZERO) > 0)
                ? giaGoc.subtract(giaSauGiam).multiply(BigDecimal.valueOf(100)).divide(giaGoc, 0, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        HomeStayUuDaiDTO dto = new HomeStayUuDaiDTO();
        dto.setId(phong.getHomeStay().getId());
        dto.setTenHomeStay(phong.getHomeStay().getTenHomeStay());
        dto.setDiaChi(phong.getHomeStay().getDiaChi());
        dto.setPhuongXa(phong.getHomeStay().getPhuongXa());
        dto.setTinhThanh(phong.getHomeStay().getTinhThanh());
        dto.setMaPhong(phong.getId());
        dto.setTenPhong(phong.getTenPhong());
        dto.setGiaGocUuDai(giaGoc);
        dto.setGiaSauGiamUuDai(giaSauGiam);
        dto.setPhanTramTietKiem(phanTramTietKiem);
        return dto;
    }

    public Map<Long, BigDecimal> getMapGiaPhongHienHanh(List<KhuyenMaiPhong> khuyenMais, LocalDate ngayHienTai) {
        List<Long> maPhongs = khuyenMais.stream()
                .map(km -> km.getPhong().getId())
                .distinct()
                .toList();

        if (maPhongs.isEmpty()) {
            return Collections.emptyMap();
        }

        return giaPhongRepository
                .findGiaPhongHienHanhTheoDanhSachPhong(maPhongs, TrangThai.DANG_HOAT_DONG, ngayHienTai)
                .stream()
                .filter(gp -> gp.getGiaPhong() != null)
                .collect(Collectors.toMap(
                        gp -> gp.getPhong().getId(),
                        GiaPhong::getGiaPhong,
                        (giaMoiNhat, giaCu) -> giaMoiNhat
                ));
    }

    public Map<Long, String> getMapAnhDaiDienHomeStay(List<Long> homeStayIds) {
        if (homeStayIds == null || homeStayIds.isEmpty()) {
            return Collections.emptyMap();
        }
        return hinhAnhHomeStayRepository.findByHomeStay_IdInAndLaAnhDaiDienTrue(homeStayIds)
                .stream()
                .collect(Collectors.toMap(
                        anh -> anh.getHomeStay().getId(),
                        HinhAnhHomeStay::getDuongDan,
                        (anhCu, anhMoi) -> anhCu
                ));
    }

    public <T> Page<T> paginateList(List<T> list, Pageable pageable) {
        if (pageable.isUnpaged()) {
            return new PageImpl<>(list, pageable, list.size());
        }
        int start = (int) pageable.getOffset();
        if (start >= list.size()) {
            return Page.empty(pageable);
        }
        int end = Math.min(start + pageable.getPageSize(), list.size());
        return new PageImpl<>(list.subList(start, end), pageable, list.size());
    }
}