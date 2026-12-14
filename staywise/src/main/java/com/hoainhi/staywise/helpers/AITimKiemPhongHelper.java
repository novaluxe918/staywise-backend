
package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.AIPhongUngVien;
import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;
import com.hoainhi.staywise.dtos.PhongDeXuatAI;
import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.LoaiNganSachAI;
import com.hoainhi.staywise.enums.LoaiPhong;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import com.hoainhi.staywise.reponsitories.PhongRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class AITimKiemPhongHelper {

    private final PhongRepository phongRepository;
    private final AIPhongHelper aiPhongHelper;
    private final AIGhepPhongHelper aiGhepPhongHelper;

    public List<HomeStayDeXuatAI> timKiemPhong(
            YeuCauTimKiemAI yeuCau) {


        Integer nguoiLonYeuCau = yeuCau.getNguoiLon();
        Integer treEmYeuCau = yeuCau.getTreEm();

        int nguoiLon = nguoiLonYeuCau == null ? 2 : nguoiLonYeuCau;
        int treEm = treEmYeuCau == null ? 0 : treEmYeuCau;

        if (nguoiLon < 0 || treEm < 0 || nguoiLon + treEm == 0) {
            throw new IllegalArgumentException(
                    "Số lượng khách không hợp lệ."
            );
        }

        LocalDate ngayNhan = yeuCau.getNgayNhanPhong();
        LocalDate ngayTra = yeuCau.getNgayTraPhong();

        boolean coNgay = ngayNhan != null && ngayTra != null;

        if ((ngayNhan == null && ngayTra != null)
                || (ngayNhan != null && ngayTra == null)) {
            throw new IllegalArgumentException(
                    "Vui lòng cung cấp đầy đủ ngày nhận và trả phòng."
            );
        }


        if (coNgay && !ngayTra.isAfter(ngayNhan)) {
            throw new IllegalArgumentException(
                    "Ngày trả phòng phải sau ngày nhận phòng."
            );
        }

        if (yeuCau.getNganSach() != null
                && yeuCau.getNganSach().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Ngân sách phải lớn hơn 0."
            );
        }


        if (yeuCau.getNganSach() != null
                && yeuCau.getLoaiNganSach() == LoaiNganSachAI.TOAN_BO_CHUYEN_DI
                && !coNgay) {

            throw new IllegalArgumentException(
                    "Vui lòng cung cấp ngày nhận và trả phòng để kiểm tra tổng ngân sách.");
        }
        List<Phong> danhSachPhong =
                phongRepository.timPhongUngVienChoAI(
                        TrangThaiPhong.HOAT_DONG,
                        TrangThaiHomeStay.DA_DUYET,
                        yeuCau.getTinhThanh(),
                        yeuCau.getPhuongXa(),
                        yeuCau.getTheLoaiHomeStay(),
                        chuyenLoaiPhong(yeuCau.getLoaiPhong())
                );

        if (danhSachPhong.isEmpty()) {
            return Collections.emptyList();
        }

        List<AIPhongUngVien> phongUngViens =
                danhSachPhong.stream()
                        .map(aiPhongHelper::taoPhongUngVien)
                        .toList();

        if (coNgay) {

            phongUngViens =
                    aiPhongHelper.kiemTraLichDatVaGia(
                            phongUngViens,
                            ngayNhan,
                            ngayTra
                    );

        } else {


            phongUngViens =
                    aiPhongHelper.layGiaPhongHienTai(phongUngViens);
        }

        if (phongUngViens.isEmpty()) {
            return Collections.emptyList();
        }


        Map<Long, List<AIPhongUngVien>> phongTheoHomeStay =
                phongUngViens.stream()
                        .collect(Collectors.groupingBy(
                                p -> p.getPhong()
                                        .getHomeStay()
                                        .getId()
                        ));

        List<HomeStayDeXuatAI> ketQua = new ArrayList<>();

        // 9. Tìm phương án ghép phòng tốt nhất
        for (List<AIPhongUngVien> danhSach
                : phongTheoHomeStay.values()) {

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

            // 10. Lấy thông tin HomeStay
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

            // 11. Chuyển danh sách phòng sang DTO
            List<PhongDeXuatAI> danhSachDTO =
                    phuongAn.stream()
                            .map(aiPhongHelper::chuyenSangDTO)
                            .toList();

            dto.setDanhSachPhong(danhSachDTO);


            if (coNgay) {


                BigDecimal tongTien = phuongAn.stream()
                        .map(AIPhongUngVien::getTongTien)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                dto.setTongTien(tongTien);

            } else {

                BigDecimal giaMotDem = phuongAn.stream()
                        .map(AIPhongUngVien::getTongTien)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                dto.setTongTien(giaMotDem);
            }

            ketQua.add(dto);
        }

        // 13. Sắp xếp theo tổng tiền tăng dần
        if (coNgay) {
            ketQua.sort(
                    Comparator.comparing(
                            HomeStayDeXuatAI::getTongTien
                    )
            );
        }

        return ketQua;
    }

    // 14. Chuyển tên loại phòng thành enum
    private LoaiPhong chuyenLoaiPhong(String loaiPhong) {

        if (loaiPhong == null || loaiPhong.isBlank()) {
            return null;
        }

        return switch (loaiPhong.trim().toLowerCase()) {
            case "phòng đơn" -> LoaiPhong.PHONG_DON;
            case "phòng đôi" -> LoaiPhong.PHONG_DOI;
            case "phòng gia đình" -> LoaiPhong.PHONG_GIA_DINH;
            case "phòng dorm" -> LoaiPhong.PHONG_DORM;
            case "phòng vip" -> LoaiPhong.PHONG_VIP;
            case "phòng studio" -> LoaiPhong.PHONG_STUDIO;
            case "phòng bungalow" -> LoaiPhong.PHONG_BUNGALOW;

            default -> throw new IllegalArgumentException(
                    "Loại phòng không hợp lệ: " + loaiPhong
            );
        };
    }
}
