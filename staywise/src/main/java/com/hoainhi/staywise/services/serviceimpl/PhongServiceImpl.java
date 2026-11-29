package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.ChiTietGiuongDTO;
import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.dtos.SoNguoiDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiPhong;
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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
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

        Page<Phong> pagePhong;

        boolean coTuKhoa = tuKhoa != null && !tuKhoa.trim().isEmpty();

        if (maHomeStay == null) {
            return Page.empty(pageable);
        }

        if (coTuKhoa) {
            pagePhong = phongRepository
                    .findByHomeStay_IdAndTenPhongContainingIgnoreCaseAndTrangThaiPhongNot(
                            maHomeStay,
                            tuKhoa.trim(),
                            TrangThaiPhong.DA_XOA,
                            pageable
                    );
        } else {
            pagePhong = phongRepository
                    .findByHomeStay_IdAndTrangThaiPhongNot(
                            maHomeStay,
                            TrangThaiPhong.DA_XOA,
                            pageable
                    );
        }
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

            // 4. Mapping danh sách sức chứa
            dto.setDanhSachSoNguoi(
                    phong.getSoNguois().stream()
                            .map(soNguoi -> {

                                SoNguoiDTO soNguoiDTO = new SoNguoiDTO();

                                soNguoiDTO.setId(soNguoi.getId());
                                soNguoiDTO.setSoLuong(soNguoi.getSoLuong());
                                soNguoiDTO.setTheLoaiNguoi(
                                        soNguoi.getTheLoaiNguoi()
                                );

                                return soNguoiDTO;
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

    private void luuTienIchPhong(
            Phong phong,
            List<Long> danhSachMaTienIch) {

        if (danhSachMaTienIch == null) {
            return;
        }

        // Xóa tiện nghi phòng cũ
        tienIchPhongRepository.deleteByPhong_Id(phong.getId());

        // Loại bỏ ID trùng nhau
        List<Long> ids = danhSachMaTienIch.stream()
                .distinct()
                .toList();

        // Lấy tiện ích từ database
        List<TienIch> danhSachTienIch =
                tienIchRepository.findAllById(ids);

        if (danhSachTienIch.size() != ids.size()) {
            throw new RuntimeException("Có tiện ích không tồn tại!");
        }

        List<TienIchPhong> danhSachLuu = new ArrayList<>();

        for (TienIch tienIch : danhSachTienIch) {

            if (tienIch.getTheLoaiTienIch() == null
                    || tienIch.getTheLoaiTienIch().getTenTheLoai() == null
                    || !"Tiện nghi phòng".equalsIgnoreCase(
                    tienIch.getTheLoaiTienIch()
                            .getTenTheLoai().trim())) {

                throw new RuntimeException(
                        "Chỉ được chọn tiện ích thuộc loại Tiện nghi phòng!");
            }

            TienIchPhong item = new TienIchPhong();

            item.setPhong(phong);
            item.setTienIch(tienIch);

            danhSachLuu.add(item);
        }

        tienIchPhongRepository.saveAll(danhSachLuu);
    }

    private void luuDanhSachSoNguoi(
            Phong phong,
            List<SoNguoiDTO> danhSachSoNguoi) {

        if (danhSachSoNguoi == null) {
            return;
        }

        // Xóa số người cũ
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

        Set<ConstraintViolation<PhongDTO>> violations =
                themMoi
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
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy phòng!"));


        if (themMoi) {

            HomeStay homeStay = homeStayRepository.findById(dto.getMaHomeStay())
                    .orElseThrow(() ->
                            new RuntimeException("Không tìm thấy homestay!"));

            if (homeStay.getTrangThaiHomeStay()
                    != TrangThaiHomeStay.DA_DUYET) {

                throw new RuntimeException(
                        "HomeStay chưa được duyệt hoặc không còn hoạt động!");
            }

            phong.setHomeStay(homeStay);
            phong.setTrangThaiPhong(TrangThaiPhong.HOAT_DONG);
            phong.setNgayTao(LocalDateTime.now());
        }

        // 4. Cập nhật thông tin phòng
        phong.setTenPhong(
                dto.getTenPhong() != null
                        ? dto.getTenPhong()
                        : phong.getTenPhong()
        );

        phong.setMoTa(
                dto.getMoTa() != null
                        ? dto.getMoTa()
                        : phong.getMoTa()
        );

        phong.setDienTich(
                dto.getDienTich() != null
                        ? dto.getDienTich()
                        : phong.getDienTich()
        );

        phong.setLoaiPhong(
                dto.getLoaiPhong() != null
                        ? dto.getLoaiPhong()
                        : phong.getLoaiPhong()
        );

        // 5. Lưu danh sách giường
        luuDanhSachGiuong(phong, dto.getDanhSachGiuong());


        phong = phongRepository.saveAndFlush(phong);

        luuTienIchPhong(phong, dto.getDanhSachMaTienIch());

        luuDanhSachSoNguoi(phong, dto.getDanhSachSoNguoi());

        return themMoi
                ? "Thêm thông tin phòng thành công!"
                : "Cập nhật thông tin phòng thành công!";
    }


}
