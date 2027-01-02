package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.HomeStayUuDaiDTO;
import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.dtos.UuDaiClientDTO;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.KhuyenMaiPhong;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.helpers.KhuyenMaiPhongHelper;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.KhuyenMaiPhongRepository;
import com.hoainhi.staywise.services.KhuyenMaiPhongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class KhuyenMaiPhongServiceImpl implements KhuyenMaiPhongService {

    @Autowired
    private KhuyenMaiPhongRepository khuyenMaiPhongRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private KhuyenMaiPhongHelper khuyenMaiPhongHelper;

    @Override
    @Transactional
    public String saveKhuyenMai(KhuyenMaiPhongDTO dto, Long maHomeStay) {
        NguoiDung nguoiDung = khuyenMaiPhongHelper.getAuthenticatedManager();
        Phong phong = khuyenMaiPhongHelper.validateAndGetPhong(dto.getMaPhong(), maHomeStay, nguoiDung);
        khuyenMaiPhongHelper.validateKhuyenMaiInput(dto);

        boolean isUpdate = (dto.getId() != null);
        KhuyenMaiPhong khuyenMai = isUpdate
                ? khuyenMaiPhongHelper.getAndValidateExistingKhuyenMai(dto.getId(), maHomeStay)
                : khuyenMaiPhongHelper.createNewKhuyenMai(nguoiDung);

        TrangThaiKhuyenMai trangThaiMoi = khuyenMaiPhongHelper.xacDinhTrangThaiSauKhiLuu(dto, khuyenMai, isUpdate);

        if (trangThaiMoi == TrangThaiKhuyenMai.DANG_HOAT_DONG) {
            khuyenMaiPhongHelper.validateNoOverlap(phong.getId(), dto, khuyenMai.getId());
        }

        khuyenMai.setTenKhuyenMai(dto.getTenKhuyenMai().trim());
        khuyenMai.setLoaiGiam(dto.getLoaiGiam());
        khuyenMai.setGiaTriGiam(dto.getGiaTriGiam());
        khuyenMai.setNgayBatDau(dto.getNgayBatDau());
        khuyenMai.setNgayKetThuc(dto.getNgayKetThuc());
        khuyenMai.setPhong(phong);
        khuyenMai.setTrangThaiKhuyenMai(trangThaiMoi);

        khuyenMaiPhongRepository.save(khuyenMai);

        return isUpdate
                ? "Cập nhật chương trình giảm giá thành công!"
                : "Tạo chương trình giảm giá thành công!";
    }

    @Override
    @Transactional
    public void xoa(Long id) {
        NguoiDung user = khuyenMaiPhongHelper.getAuthenticatedManager();
        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.DA_XOA) {
            throw new RuntimeException("Khuyến mãi này đã bị xóa trước đó!");
        }

        if (user.getVaiTro() == VaiTro.OWNER
                && !km.getPhong().getHomeStay().getNguoiDung().getId().equals(user.getId())) {
            throw new RuntimeException("Bạn không có quyền xóa khuyến mãi của HomeStay khác!");
        }

        if (km.getTrangThaiKhuyenMai() == TrangThaiKhuyenMai.BI_KHOA && user.getVaiTro() != VaiTro.ADMIN) {
            throw new RuntimeException("Khuyến mãi đang bị ADMIN khóa, không thể xóa!");
        }

        km.setTrangThaiKhuyenMai(TrangThaiKhuyenMai.DA_XOA);
        khuyenMaiPhongRepository.save(km);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(Long maHomeStay, Pageable pageable) {
        NguoiDung user = khuyenMaiPhongHelper.getAuthenticatedManager();
        HomeStay hs = homeStayRepository.findById(maHomeStay)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy HomeStay"));
        if (user.getVaiTro() == VaiTro.OWNER
                && (hs.getNguoiDung() == null || !hs.getNguoiDung().getId().equals(user.getId()))) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền xem khuyến mãi của HomeStay này"
            );
        }

        Page<KhuyenMaiPhong> danhSach = khuyenMaiPhongRepository
                .findAllByPhong_HomeStay_IdAndTrangThaiKhuyenMaiNot(
                        maHomeStay, TrangThaiKhuyenMai.DA_XOA, pageable
                );
        return danhSach.map(khuyenMaiPhongHelper::mapToKhuyenMaiDTO);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<KhuyenMaiPhongDTO> getAllKhuyenMai(Pageable pageable) {
        khuyenMaiPhongHelper.getAuthenticatedAdmin();
        Page<KhuyenMaiPhong> danhSach = khuyenMaiPhongRepository
                .findAllByTrangThaiKhuyenMaiNot(TrangThaiKhuyenMai.DA_XOA, pageable);
        return danhSach.map(khuyenMaiPhongHelper::mapToKhuyenMaiDTO);
    }

    @Override
    @Transactional
    public String khoaKhuyenMai(Long id, String lyDo) {
        NguoiDung admin = khuyenMaiPhongHelper.getAuthenticatedAdmin();

        if (lyDo == null || lyDo.trim().isEmpty()) {
            throw new RuntimeException("Vui lòng nhập lý do khóa!");
        }

        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() != TrangThaiKhuyenMai.DANG_HOAT_DONG) {
            throw new RuntimeException("Chỉ có thể khóa khuyến mãi đang hoạt động!");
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
        khuyenMaiPhongHelper.getAuthenticatedAdmin();

        KhuyenMaiPhong km = khuyenMaiPhongRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy khuyến mãi!"));

        if (km.getTrangThaiKhuyenMai() != TrangThaiKhuyenMai.BI_KHOA) {
            throw new RuntimeException("Khuyến mãi hiện không bị khóa!");
        }

        km.setTrangThaiKhuyenMai(
                km.getNgayKetThuc().isAfter(LocalDateTime.now())
                        ? TrangThaiKhuyenMai.DANG_HOAT_DONG
                        : TrangThaiKhuyenMai.HET_HAN
        );
        km.setLyDoKiemDuyet(null);
        km.setNgayKiemDuyet(null);
        km.setNguoiKiemDuyet(null);

        khuyenMaiPhongRepository.save(km);
        return "Mở khóa khuyến mãi thành công!";
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void tuDongCapNhatKhuyenMaiHetHan() {
        khuyenMaiPhongRepository.capNhatKhuyenMaiHetHan(
                TrangThaiKhuyenMai.DANG_HOAT_DONG,
                TrangThaiKhuyenMai.HET_HAN,
                LocalDateTime.now()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<UuDaiClientDTO> getDanhSachUuDaiClient(Pageable pageable) {
        Page<KhuyenMaiPhong> pageKM = khuyenMaiPhongRepository.findUuDaiClient(
                TrangThaiKhuyenMai.DANG_HOAT_DONG,
                LocalDateTime.now(),
                TrangThaiPhong.HOAT_DONG,
                TrangThaiHomeStay.DA_DUYET,
                pageable
        );

        if (pageKM.isEmpty()) {
            return Page.empty(pageable);
        }

        List<KhuyenMaiPhong> listKM = pageKM.getContent();
        Map<Long, BigDecimal> mapGiaPhong = khuyenMaiPhongHelper.getMapGiaPhongHienHanh(listKM, LocalDate.now());
        List<Long> homeStayIds = listKM.stream()
                .map(km -> km.getPhong().getHomeStay().getId())
                .distinct()
                .toList();
        Map<Long, String> mapAnhDaiDien = khuyenMaiPhongHelper.getMapAnhDaiDienHomeStay(homeStayIds);

        return pageKM.map(km -> {
            Long phongId = km.getPhong().getId();
            Long maHomeStay = km.getPhong().getHomeStay().getId();
            return khuyenMaiPhongHelper.mapToUuDaiClientDTO(
                    km,
                    mapGiaPhong.get(phongId),
                    mapAnhDaiDien.get(maHomeStay)
            );
        });
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HomeStayUuDaiDTO> getDanhSachHomeStayUuDai(Pageable pageable) {
        List<KhuyenMaiPhong> danhSachKhuyenMai = khuyenMaiPhongRepository.findAllUuDaiHomestay(
                TrangThaiKhuyenMai.DANG_HOAT_DONG,
                LocalDateTime.now(),
                TrangThaiPhong.HOAT_DONG,
                TrangThaiHomeStay.DA_DUYET
        );

        if (danhSachKhuyenMai.isEmpty()) {
            return Page.empty(pageable);
        }

        Map<Long, BigDecimal> mapGiaPhong = khuyenMaiPhongHelper.getMapGiaPhongHienHanh(danhSachKhuyenMai, LocalDate.now());

        List<HomeStayUuDaiDTO> danhSachHomeStay = danhSachKhuyenMai.stream()
                .filter(km -> mapGiaPhong.containsKey(km.getPhong().getId()))
                .map(km -> khuyenMaiPhongHelper.mapToHomeStayUuDaiDTO(km, mapGiaPhong.get(km.getPhong().getId())))
                .collect(Collectors.toMap(
                        HomeStayUuDaiDTO::getId,
                        Function.identity(),
                        BinaryOperator.minBy(Comparator.comparing(HomeStayUuDaiDTO::getGiaSauGiamUuDai))
                ))
                .values()
                .stream()
                .sorted(Comparator.comparing(HomeStayUuDaiDTO::getGiaSauGiamUuDai)
                        .thenComparing(HomeStayUuDaiDTO::getId))
                .toList();

        if (danhSachHomeStay.isEmpty()) {
            return Page.empty(pageable);
        }

        Page<HomeStayUuDaiDTO> pageKetQua = khuyenMaiPhongHelper.paginateList(danhSachHomeStay, pageable);
        List<Long> pageHomeStayIds = pageKetQua.getContent().stream()
                .map(HomeStayUuDaiDTO::getId)
                .toList();
        Map<Long, String> mapAnh = khuyenMaiPhongHelper.getMapAnhDaiDienHomeStay(pageHomeStayIds);

        pageKetQua.getContent().forEach(dto -> dto.setAnhDaiDien(mapAnh.get(dto.getId())));

        return pageKetQua;
    }
}