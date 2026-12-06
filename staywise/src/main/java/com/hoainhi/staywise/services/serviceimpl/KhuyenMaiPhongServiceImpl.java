package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.dtos.UuDaiClientDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.*;
import com.hoainhi.staywise.reponsitories.*;
import com.hoainhi.staywise.services.KhuyenMaiPhongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

@Service
public class KhuyenMaiPhongServiceImpl implements KhuyenMaiPhongService {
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

    @Override
    @Transactional
    public String saveKhuyenMai(KhuyenMaiPhongDTO dto, Long maHomeStay) {
        NguoiDung nguoiDung = getAuthenticatedUser();
        Phong phong = validateAndGetPhong(dto.getMaPhong(), maHomeStay, nguoiDung);
        validateKhuyenMaiInput(dto);

        boolean isUpdate = (dto.getId() != null);
        KhuyenMaiPhong khuyenMai = isUpdate
                ? getAndValidateExistingKhuyenMai(dto.getId(), maHomeStay)
                : createNewKhuyenMai(nguoiDung);

        validateNoOverlap(phong.getId(), dto, khuyenMai.getId());

        mapDtoToEntity(dto, khuyenMai, phong, isUpdate);
        khuyenMaiPhongRepository.save(khuyenMai);

        return isUpdate
                ? "Cập nhật chương trình giảm giá thành công!"
                : "Tạo chương trình giảm giá thành công!";
    }


    private NguoiDung getAuthenticatedUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new RuntimeException("Vui lòng đăng nhập!");
        }

        NguoiDung user = nguoiDungRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng!"));

        if (user.getVaiTro() != VaiTro.ADMIN && user.getVaiTro() != VaiTro.OWNER) {
            throw new RuntimeException("Bạn không có quyền quản lý chương trình giảm giá!");
        }
        return user;
    }

    private Phong validateAndGetPhong(Long maPhong, Long maHomeStay, NguoiDung user) {
        if (maHomeStay == null) {
            throw new RuntimeException("Vui lòng chọn HomeStay!");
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


    private void validateKhuyenMaiInput(KhuyenMaiPhongDTO dto) {
        if (dto.getNgayBatDau() == null || dto.getNgayKetThuc() == null) {
            throw new RuntimeException("Vui lòng chọn thời gian giảm giá!");
        }
        if (!dto.getNgayBatDau().isBefore(dto.getNgayKetThuc())) {
            throw new RuntimeException("Ngày bắt đầu phải trước ngày kết thúc!");
        }
        if (dto.getGiaTriGiam() == null || dto.getGiaTriGiam().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException("Giá trị giảm phải lớn hơn 0!");
        }
        if (dto.getLoaiGiam() == LoaiGiam.PHAN_TRAM
                && dto.getGiaTriGiam().compareTo(new BigDecimal("100")) > 0) {
            throw new RuntimeException("Phần trăm giảm không được vượt quá 100%!");
        }
    }

    private void validateNoOverlap(Long phongId, KhuyenMaiPhongDTO dto, Long excludeId) {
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

    private KhuyenMaiPhong createNewKhuyenMai(NguoiDung nguoiDung) {
        KhuyenMaiPhong km = new KhuyenMaiPhong();
        km.setNguoiTao(nguoiDung);
        return km;
    }

    private KhuyenMaiPhong getAndValidateExistingKhuyenMai(Long id, Long maHomeStay) {
        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.DA_XOA) {
            throw new RuntimeException("Khuyến mãi đã bị xóa!");
        }
        if (!km.getPhong().getHomeStay().getId().equals(maHomeStay)) {
            throw new RuntimeException("Khuyến mãi không thuộc HomeStay đang chọn!");
        }

        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.BI_KHOA) {
            throw new RuntimeException(
                    "Khuyến mãi đã bị ADMIN khóa, bạn không thể chỉnh sửa!"
            );
        }
        return km;
    }

    private void mapDtoToEntity(KhuyenMaiPhongDTO dto, KhuyenMaiPhong km, Phong phong, boolean isUpdate) {
        km.setTenKhuyenMai(dto.getTenKhuyenMai());
        km.setLoaiGiam(dto.getLoaiGiam());
        km.setGiaTriGiam(dto.getGiaTriGiam());
        km.setNgayBatDau(dto.getNgayBatDau());
        km.setNgayKetThuc(dto.getNgayKetThuc());
        km.setPhong(phong);

        if (!isUpdate) {
            km.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.DANG_HOAT_DONG);

        } else if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.KHONG_HOAT_DONG) {
            km.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.KHONG_HOAT_DONG);

        } else {
            km.setTrangThaiKhuyenMai(
                    dto.getNgayKetThuc().isAfter(LocalDateTime.now())
                            ? TrangThaiKhuyenMai.DANG_HOAT_DONG
                            : TrangThaiKhuyenMai.HET_HAN
            );
        }
    }

    @Override
    public Page<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(Long maHomeStay, Pageable pageable) {
        Page<KhuyenMaiPhong> danhSach = khuyenMaiPhongRepository.findAllByPhong_HomeStay_IdAndTrangThaiKhuyenMaiNot(
                maHomeStay, TrangThaiKhuyenMai.DA_XOA, pageable
        );

        return danhSach.map(km -> {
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
        });
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void tuDongCapNhatKhuyenMaiHetHan() {

        int soLuong = khuyenMaiPhongRepository.capNhatKhuyenMaiHetHan(
                TrangThaiKhuyenMai.DANG_HOAT_DONG,
                TrangThaiKhuyenMai.HET_HAN,
                LocalDateTime.now()
        );

        if (soLuong > 0) {
            System.out.println(
                    "Đã tự động cập nhật " + soLuong + " khuyến mãi hết hạn."
            );
        }
    }

    @Override
    public void xoa(Long id) {
        KhuyenMaiPhong khuyenMai = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi"));

        khuyenMai.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.DA_XOA);

        khuyenMaiPhongRepository.save(khuyenMai);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KhuyenMaiPhongDTO> getAllKhuyenMai(Pageable pageable) {
        NguoiDung admin = getAuthenticatedUser();

        if (admin.getVaiTro() != VaiTro.ADMIN) {
            throw new RuntimeException("Chỉ ADMIN mới có quyền này!");
        }

        Page<KhuyenMaiPhong> danhSach =
                khuyenMaiPhongRepository.findAllByTrangThaiKhuyenMaiNot(
                        TrangThaiKhuyenMai.DA_XOA,
                        pageable
                );

        return danhSach.map(km -> {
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
        });
    }

    @Override
    @Transactional
    public String khoaKhuyenMai(Long id, String lyDo) {
        NguoiDung admin = getAuthenticatedUser();

        if (admin.getVaiTro() != VaiTro.ADMIN) {
            throw new RuntimeException("Chỉ ADMIN mới có quyền khóa!");
        }

        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập lý do khóa!");
        }

        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() != TrangThaiKhuyenMai.DANG_HOAT_DONG) {
            throw new RuntimeException(
                    "Chỉ có thể khóa khuyến mãi đang hoạt động!"
            );
        }

        km.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.BI_KHOA);
        km.setLyDoKiemDuyet(lyDo.trim());
        km.setNgayKiemDuyet(LocalDateTime.now());
        km.setNguoiKiemDuyet(admin);

        khuyenMaiPhongRepository.save(km);

        return "Khóa khuyến mãi thành công!";
    }

    @Override
    @Transactional
    public String moKhoaKhuyenMai(Long id) {
        NguoiDung admin = getAuthenticatedUser();

        if (admin.getVaiTro() != VaiTro.ADMIN) {
            throw new RuntimeException("Chỉ ADMIN mới có quyền mở khóa!");
        }

        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() != TrangThaiKhuyenMai.BI_KHOA) {
            throw new RuntimeException("Khuyến mãi hiện không bị khóa!");
        }

        if (km.getNgayKetThuc().isAfter(LocalDateTime.now())) {
            km.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.DANG_HOAT_DONG);
        } else {
            km.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.HET_HAN);
        }


        km.setLyDoKiemDuyet(null);
        km.setNgayKiemDuyet(null);
        km.setNguoiKiemDuyet(null);

        khuyenMaiPhongRepository.save(km);

        return "Mở khóa khuyến mãi thành công!";
    }

    private BigDecimal tinhGiaSauGiam(
            BigDecimal giaGoc,
            LoaiGiam loaiGiam,
            BigDecimal giaTriGiam
    ) {
        BigDecimal giaSauGiam;

        if (loaiGiam == LoaiGiam.PHAN_TRAM) {
            BigDecimal phanTramConLai =
                    new BigDecimal("100").subtract(giaTriGiam);

            giaSauGiam = giaGoc
                    .multiply(phanTramConLai)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        } else {
            giaSauGiam = giaGoc.subtract(giaTriGiam);
        }

        return giaSauGiam.max(BigDecimal.ZERO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UuDaiClientDTO> getDanhSachUuDaiClient(Pageable pageable) {

        LocalDateTime now = LocalDateTime.now();

        Page<KhuyenMaiPhong> danhSach =
                khuyenMaiPhongRepository.findUuDaiClient(
                        TrangThaiKhuyenMai.DANG_HOAT_DONG,
                        now,
                        TrangThaiPhong.HOAT_DONG,
                        TrangThaiHomeStay.DA_DUYET,
                        pageable
                );

        return danhSach.map(km -> {

            Phong phong = km.getPhong();


            GiaPhong giaPhong = giaPhongRepository
                    .findFirstByPhong_IdAndTrangThaiAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqualOrderByNgayBatDauDesc(
                            phong.getId(),
                            TrangThai.DANG_HOAT_DONG,
                            now,
                            now
                    )
                    .orElse(null);

            // Lấy ảnh đại diện Homestay
            Long maHomeStay = phong.getHomeStay().getId();

            String anhDaiDien = hinhAnhHomeStayRepository
                    .findFirstByHomeStay_IdAndLaAnhDaiDienTrue(maHomeStay)
                    .map(HinhAnhHomeStay::getDuongDan)
                    .orElse(null);

            // Tạo DTO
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

            if (giaPhong != null && giaPhong.getGiaPhong() != null) {

                BigDecimal giaGoc = giaPhong.getGiaPhong();

                BigDecimal giaSauGiam = tinhGiaSauGiam(
                        giaGoc,
                        km.getLoaiGiam(),
                        km.getGiaTriGiam()
                );

                dto.setGiaGoc(giaGoc);
                dto.setGiaSauGiam(giaSauGiam);
            }

            return dto;
        });
    }



}
