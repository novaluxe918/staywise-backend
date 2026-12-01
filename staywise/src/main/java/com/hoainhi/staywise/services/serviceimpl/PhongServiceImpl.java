package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.ChiTietGiuongDTO;
import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.dtos.SoNguoiDTO;
import com.hoainhi.staywise.dtos.TienIchDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.*;
import com.hoainhi.staywise.reponsitories.*;
import com.hoainhi.staywise.services.PhongService;
import com.hoainhi.staywise.validations.CapNhat;
import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class PhongServiceImpl implements PhongService {
    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private TienIchPhongRepository tienIchPhongRepository;

    @Autowired
    private TienIchRepository tienIchRepository;

    @Autowired
    private LoaiGiuongRepository loaiGiuongRepository;

    @Autowired
    private ChiTietGiuongRepository chiTietGiuongRepository;

    @Autowired
    private SoNguoiRepository soNguoiRepository;

    @Autowired
    private GiaPhongRepository giaPhongRepository;

    @Autowired
    private Validator validator;


    @Override
    public Page<PhongDTO> showAll(
            String tuKhoa,
            int trang,
            int kichThuoc,
            Long maHomeStay
    ) {
        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        if (maHomeStay == null) {
            return Page.empty(pageable);
        }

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

        return pagePhong.map(phong -> {
            // 1. Khởi tạo DTO
            PhongDTO dto = new PhongDTO();

            // 2. Mapping thông tin cơ bản của phòng
            dto.setId(phong.getId());
            dto.setMaHomeStay(
                    phong.getHomeStay() != null
                            ? phong.getHomeStay().getId()
                            : null
            );
            dto.setTenPhong(phong.getTenPhong());
            dto.setMoTa(phong.getMoTa());
            dto.setDienTich(phong.getDienTich());
            dto.setLoaiPhong(phong.getLoaiPhong());
            dto.setTrangThaiPhong(phong.getTrangThaiPhong());

            // 3. Mapping danh sách giường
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

            // 4. Mapping danh sách sức chứa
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

            // 5. Mapping danh sách tiện nghi phòng
            List<TienIchPhong> dsTienIchPhong = tienIchPhongRepository.findByPhong_Id(phong.getId());

            dto.setDanhSachMaTienIch(
                    dsTienIchPhong.stream()
                            .map(tp -> tp.getTienIch().getId())
                            .toList()
            );

            dto.setDanhSachTienIch(
                    dsTienIchPhong.stream()
                            .map(tp -> {
                                TienIchDTO tiDto = new TienIchDTO();
                                tiDto.setId(tp.getTienIch().getId());
                                tiDto.setTenTienIch(tp.getTienIch().getTenTienIch());
                                return tiDto;
                            })
                            .toList()
            );

            return dto;
        });
    }

    @Override
    public void xoa(Long id) {
        Phong phong = phongRepository.findById(id).orElseThrow(() -> new RuntimeException("Khong tim thay phong"));
        phong.setTrangThaiPhong(TrangThaiPhong.DA_XOA);
        phongRepository.save(phong);
    }

    private void luuDanhSachGiuong(
            Phong phong,
            List<ChiTietGiuongDTO> danhSachGiuong) {

        if (danhSachGiuong == null) {
            return;
        }

        if (phong.getChiTietGiuongs() == null) {
            phong.setChiTietGiuongs(new ArrayList<>());
        }

        // Xóa danh sách giường cũ
        phong.getChiTietGiuongs().clear();

        for (ChiTietGiuongDTO item : danhSachGiuong) {

            LoaiGiuong loaiGiuong = loaiGiuongRepository
                    .findById(item.getMaLoaiGiuong())
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy loại giường!"));

            ChiTietGiuong chiTiet = new ChiTietGiuong();

            chiTiet.setPhong(phong);
            chiTiet.setLoaiGiuong(loaiGiuong);
            chiTiet.setSoLuong(item.getSoLuong());

            phong.getChiTietGiuongs().add(chiTiet);
        }
    }

    private void luuTienIchPhong(Phong phong, List<Long> danhSachMaTienIch) {
        // Nếu không truyền field này lên (null) thì giữ nguyên tiện ích cũ, không xóa
        if (danhSachMaTienIch == null) {
            return;
        }

        // Xóa tiện nghi cũ (nếu client gửi [] thì xóa hết và dừng)
        tienIchPhongRepository.deleteByPhong_Id(phong.getId());

        List<Long> ids = danhSachMaTienIch.stream()
                .filter(Objects::nonNull)
                .distinct()
                .toList();

        if (ids.isEmpty()) {
            return;
        }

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

    private void luuDanhSachSoNguoi(
            Phong phong,
            List<SoNguoiDTO> danhSachSoNguoi) {

        if (danhSachSoNguoi == null) {
            return;
        }


        soNguoiRepository.deleteAll(
                soNguoiRepository.findByPhong_Id(phong.getId())
        );

        List<SoNguoi> danhSachLuu = new ArrayList<>();

        for (SoNguoiDTO item : danhSachSoNguoi) {

            SoNguoi soNguoi = new SoNguoi();

            soNguoi.setPhong(phong);
            soNguoi.setSoLuong(item.getSoLuong());
            soNguoi.setTheLoaiNguoi(item.getTheLoaiNguoi());

            danhSachLuu.add(soNguoi);
        }

        // Lưu toàn bộ danh sách
        soNguoiRepository.saveAll(danhSachLuu);
    }

    @Override
    @Transactional
    public String savePhong(PhongDTO dto) {
        boolean themMoi = dto.getId() == null;

        Set<ConstraintViolation<PhongDTO>> violations = themMoi
                ? validator.validate(dto, ThemMoi.class)
                : validator.validate(dto, CapNhat.class);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw new ConstraintViolationException(message, violations);
        }

        Phong phong = themMoi
                ? new Phong()
                : phongRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng!"));

        if (themMoi) {
            HomeStay homeStay = homeStayRepository.findById(dto.getMaHomeStay())
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy homestay!"));

            if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.DA_DUYET) {
                throw new RuntimeException("HomeStay chưa được duyệt hoặc không còn hoạt động!");
            }

            phong.setHomeStay(homeStay);
            phong.setTrangThaiPhong(TrangThaiPhong.HOAT_DONG);
            phong.setNgayTao(LocalDateTime.now());
        }

        if (dto.getTenPhong() != null) phong.setTenPhong(dto.getTenPhong());
        if (dto.getMoTa() != null) phong.setMoTa(dto.getMoTa());
        if (dto.getDienTich() != null) phong.setDienTich(dto.getDienTich());
        if (dto.getLoaiPhong() != null) phong.setLoaiPhong(dto.getLoaiPhong());


        phong = phongRepository.saveAndFlush(phong);

        luuDanhSachGiuong(phong, dto.getDanhSachGiuong());
        luuTienIchPhong(phong, dto.getDanhSachMaTienIch());
        luuDanhSachSoNguoi(phong, dto.getDanhSachSoNguoi());

        return themMoi
                ? "Thêm thông tin phòng thành công!"
                : "Cập nhật thông tin phòng thành công!";
    }


    private void ganThongTinGia(
            PhongDTO dto,
            Phong phong,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong
    ) {
        int soDem = (int) java.time.temporal.ChronoUnit.DAYS
                .between(ngayNhanPhong, ngayTraPhong);

        LocalDateTime dauNgay =
                ngayNhanPhong.atStartOfDay();

        LocalDateTime cuoiNgay =
                ngayTraPhong.minusDays(1).atTime(23, 59, 59);

        List<GiaPhong> danhSachGia =
                giaPhongRepository.findGiaPhongTheoNgay(
                        phong.getId(),
                        TrangThai.DANG_HOAT_DONG,
                        dauNgay,
                        cuoiNgay
                );

        BigDecimal tongTien = BigDecimal.ZERO;

        for (int i = 0; i < soDem; i++) {

            LocalDateTime ngayCanTinh =
                    ngayNhanPhong.plusDays(i).atStartOfDay();

            GiaPhong giaApDung = danhSachGia.stream()
                    .filter(gia ->
                            !gia.getNgayBatDau().isAfter(ngayCanTinh)
                                    && !gia.getNgayKetThuc().isBefore(ngayCanTinh)
                    )
                    .findFirst()
                    .orElse(null);


            if (giaApDung == null) {
                dto.setTongTien(null);
                dto.setGiaTrungBinhMoiDem(null);
                return;
            }

            tongTien = tongTien.add(giaApDung.getGiaPhong());
        }

        dto.setTongTien(tongTien);

        dto.setGiaTrungBinhMoiDem(
                tongTien.divide(
                        BigDecimal.valueOf(soDem),
                        0,
                        RoundingMode.HALF_UP
                )
        );
    }

    @Override
    public Page<PhongDTO> timKiemPhongTheoNgay(
            Long maHomeStay,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            Integer nguoiLon,
            Integer treEm,
            int trang,
            int kichThuoc) {

        // 1. Kiểm tra dữ liệu đầu vào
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

        // 2. Chuyển LocalDate thành LocalDateTime
        LocalDateTime thoiGianNhanPhong =
                ngayNhanPhong.atStartOfDay();

        LocalDateTime thoiGianTraPhong =
                ngayTraPhong.atStartOfDay();

        // 3. Tạo Pageable
        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        // 4. Các trạng thái đặt phòng đang giữ lịch
        List<TrangThaiDatPhong> danhSachTrangThai = List.of(
                TrangThaiDatPhong.CHO_XAC_NHAN,
                TrangThaiDatPhong.DA_XAC_NHAN
        );

        // 5. Truy vấn phòng theo Homestay, ngày và số người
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

        // 6. Chuyển Phong thành PhongDTO
        return pagePhong.map(phong -> {

            PhongDTO dto = new PhongDTO();

            // Thông tin phòng
            dto.setId(phong.getId());

            dto.setMaHomeStay(
                    phong.getHomeStay() != null
                            ? phong.getHomeStay().getId()
                            : null
            );

            dto.setTenPhong(phong.getTenPhong());
            dto.setMoTa(phong.getMoTa());
            dto.setDienTich(phong.getDienTich());
            dto.setLoaiPhong(phong.getLoaiPhong());
            dto.setTrangThaiPhong(phong.getTrangThaiPhong());
            ganThongTinGia(
                    dto,
                    phong,
                    ngayNhanPhong,
                    ngayTraPhong
            );

            // Danh sách giường
            dto.setDanhSachGiuong(
                    phong.getChiTietGiuongs().stream()
                            .map(chiTiet -> {

                                ChiTietGiuongDTO giuongDTO =
                                        new ChiTietGiuongDTO();

                                giuongDTO.setMaLoaiGiuong(
                                        chiTiet.getLoaiGiuong().getId()
                                );

                                giuongDTO.setTenGiuong(
                                        chiTiet.getLoaiGiuong().getTenGiuong()
                                );

                                giuongDTO.setSoLuong(
                                        chiTiet.getSoLuong()
                                );

                                return giuongDTO;
                            })
                            .toList()
            );

            // Danh sách sức chứa người
            dto.setDanhSachSoNguoi(
                    phong.getSoNguois().stream()
                            .map(soNguoi -> {

                                SoNguoiDTO soNguoiDTO =
                                        new SoNguoiDTO();

                                soNguoiDTO.setId(soNguoi.getId());

                                soNguoiDTO.setSoLuong(
                                        soNguoi.getSoLuong()
                                );

                                soNguoiDTO.setTheLoaiNguoi(
                                        soNguoi.getTheLoaiNguoi()
                                );

                                return soNguoiDTO;
                            })
                            .toList()
            );

            List<TienIchDTO> danhSachTienIch = phong.getTienIchPhongs()
                    .stream()
                    .filter(tip -> tip.getTienIch() != null)
                    .map(tip -> {
                        TienIchDTO tienIchDTO = new TienIchDTO();

                        tienIchDTO.setId(tip.getTienIch().getId());
                        tienIchDTO.setTenTienIch(tip.getTienIch().getTenTienIch());

                        return tienIchDTO;
                    })
                    .toList();

            dto.setDanhSachTienIch(danhSachTienIch);

            dto.setDanhSachMaTienIch(
                    danhSachTienIch.stream()
                            .map(TienIchDTO::getId)
                            .toList()
            );

            return dto;
        });
    }



}
