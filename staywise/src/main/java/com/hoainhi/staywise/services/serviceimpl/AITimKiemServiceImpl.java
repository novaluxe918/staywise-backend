package com.hoainhi.staywise.services.serviceimpl;


import com.hoainhi.staywise.dtos.AIPhongUngVien;
import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;
import com.hoainhi.staywise.dtos.PhongDeXuatAI;
import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;

import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.Phong;

import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiPhong;

import com.hoainhi.staywise.helpers.AIGhepPhongHelper;
import com.hoainhi.staywise.helpers.AIPhongHelper;
import com.hoainhi.staywise.reponsitories.PhongRepository;

import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.AITimKiemService;


import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AITimKiemServiceImpl implements AITimKiemService {

    private final AIService aiService;
    private final PhongRepository phongRepository;
    private final AIPhongHelper aiPhongHelper;
    private final AIGhepPhongHelper aiGhepPhongHelper;

    public AITimKiemServiceImpl(
            AIService aiService,
            PhongRepository phongRepository,
            AIPhongHelper aiPhongHelper,
            AIGhepPhongHelper aiGhepPhongHelper
    ) {
        this.aiService = aiService;
        this.phongRepository = phongRepository;
        this.aiPhongHelper = aiPhongHelper;
        this.aiGhepPhongHelper = aiGhepPhongHelper;
    }

    @Override
    public List<HomeStayDeXuatAI> timKiemHomeStay(String prompt) {

        // 1. Gọi Gemini phân tích yêu cầu
        YeuCauTimKiemAI yeuCau =
                aiService.phanTichYeuCauTimKiem(prompt);

        if (yeuCau == null) {
            throw new IllegalArgumentException(
                    "Không thể phân tích yêu cầu tìm kiếm."
            );
        }

        // 2. Kiểm tra số lượng khách
        int nguoiLon = yeuCau.getNguoiLon() == null
                ? 0 : yeuCau.getNguoiLon();

        int treEm = yeuCau.getTreEm() == null
                ? 0 : yeuCau.getTreEm();

        if (nguoiLon < 0 || treEm < 0
                || nguoiLon + treEm == 0) {
            throw new IllegalArgumentException(
                    "Số lượng khách không hợp lệ."
            );
        }

        // 3. Kiểm tra ngày nhận và trả phòng
        LocalDate ngayNhan = yeuCau.getNgayNhanPhong();
        LocalDate ngayTra = yeuCau.getNgayTraPhong();

        boolean coNgay = ngayNhan != null && ngayTra != null;

        if ((ngayNhan == null) != (ngayTra == null)) {
            throw new IllegalArgumentException(
                    "Vui lòng cung cấp cả ngày nhận và ngày trả phòng."
            );
        }

        if (coNgay && !ngayTra.isAfter(ngayNhan)) {
            throw new IllegalArgumentException(
                    "Ngày trả phòng phải sau ngày nhận phòng."
            );
        }

        // Không thể kiểm tra ngân sách nếu chưa có ngày
        if (yeuCau.getNganSach() != null && !coNgay) {
            throw new IllegalArgumentException(
                    "Vui lòng cung cấp ngày nhận và trả phòng để kiểm tra ngân sách."
            );
        }

        // Có ngân sách nhưng chưa xác định phạm vi ngân sách
        if (yeuCau.getNganSach() != null
                && yeuCau.getLoaiNganSach() == null) {
            throw new IllegalArgumentException(
                    "Vui lòng cho biết ngân sách theo đêm hay toàn bộ chuyến đi."
            );
        }

        // 4. Lấy phòng ứng viên từ database
        List<Phong> danhSachPhong =
                phongRepository.timPhongUngVienChoAI(
                        TrangThaiPhong.HOAT_DONG,
                        TrangThaiHomeStay.DA_DUYET,
                        yeuCau.getTinhThanh(),
                        yeuCau.getPhuongXa(),
                        yeuCau.getTheLoaiHomeStay(),
                        yeuCau.getLoaiPhong()
                );


        if (danhSachPhong.isEmpty()) {
            return Collections.emptyList();
        }

        // 5. Tạo thông tin sức chứa cho từng phòng
        List<AIPhongUngVien> phongUngViens = danhSachPhong.stream()
                .map(aiPhongHelper::taoPhongUngVien)
                .toList();

        // 6. Nếu có ngày thì kiểm tra lịch đặt và giá
        if (coNgay) {

            phongUngViens = aiPhongHelper.kiemTraLichDatVaGia(
                    phongUngViens,
                    ngayNhan,
                    ngayTra
            );

            if (phongUngViens.isEmpty()) {
                return Collections.emptyList();
            }
        }

        // 7. Gom phòng theo từng HomeStay
        Map<Long, List<AIPhongUngVien>> phongTheoHomeStay =
                phongUngViens.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.getPhong()
                                        .getHomeStay()
                                        .getId()
                        ));

        // 8. Tìm phương án ghép phòng tốt nhất
        List<HomeStayDeXuatAI> ketQua = new ArrayList<>();

        for (List<AIPhongUngVien> danhSach : phongTheoHomeStay.values()) {

            List<AIPhongUngVien> phuongAn =
                    aiGhepPhongHelper.timPhuongAnTotNhat(
                            danhSach,
                            nguoiLon,
                            treEm,
                            coNgay,
                            yeuCau.getNganSach(),
                            yeuCau.getLoaiNganSach()
                    );

            if (phuongAn.isEmpty()) {
                continue;
            }

            HomeStay homeStay = danhSach.get(0)
                    .getPhong()
                    .getHomeStay();

            HomeStayDeXuatAI dto = new HomeStayDeXuatAI();

            dto.setMaHomeStay(homeStay.getId());
            dto.setTenHomeStay(homeStay.getTenHomeStay());
            dto.setDiaChi(homeStay.getDiaChi());
            dto.setTinhThanh(homeStay.getTinhThanh());
            dto.setPhuongXa(homeStay.getPhuongXa());

            dto.setTheLoaiHomeStay(
                    homeStay.getTheLoaiHomeStay() == null
                            ? null
                            : homeStay.getTheLoaiHomeStay().getLabel()
            );

            // Chuyển danh sách phòng sang DTO
            List<PhongDeXuatAI> danhSachDTO = phuongAn.stream()
                    .map(aiPhongHelper::chuyenSangDTO)
                    .toList();

            dto.setDanhSachPhong(danhSachDTO);

            // Tính tổng tiền các phòng đã chọn
            if (coNgay) {
                BigDecimal tongTien = phuongAn.stream()
                        .map(AIPhongUngVien::getTongTien)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                dto.setTongTien(tongTien);
            } else {
                dto.setTongTien(null);
            }

            ketQua.add(dto);
        }

        // 9. Sắp xếp HomeStay theo tổng tiền tăng dần
        if (coNgay) {
            ketQua.sort(Comparator.comparing(
                    HomeStayDeXuatAI::getTongTien
            ));
        }

        return ketQua;
    }
}