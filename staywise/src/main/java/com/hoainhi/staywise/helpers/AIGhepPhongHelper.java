package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.AIPhongUngVien;
import com.hoainhi.staywise.enums.LoaiNganSachAI;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class AIGhepPhongHelper {

    public List<AIPhongUngVien> timPhuongAnTotNhat(
            List<AIPhongUngVien> danhSachPhong,
            int nguoiLon,
            int treEm,
            boolean coNgay,
            BigDecimal nganSach,
            LoaiNganSachAI loaiNganSach
    ) {

        PhuongAnTotNhat ketQua = new PhuongAnTotNhat();

        timKiemToHopPhong(
                danhSachPhong,
                0,
                new ArrayList<>(),
                0,
                0,
                BigDecimal.ZERO,
                nguoiLon,
                treEm,
                coNgay,
                nganSach,
                loaiNganSach,
                ketQua
        );

        return ketQua.danhSachPhong;
    }

    // Thử các tổ hợp phòng
    private void timKiemToHopPhong(
            List<AIPhongUngVien> danhSachPhong,
            int viTri,
            List<AIPhongUngVien> phongDangChon,
            int tongNguoiLon,
            int tongTreEm,
            BigDecimal tongTien,
            int nguoiLonCan,
            int treEmCan,
            boolean coNgay,
            BigDecimal nganSach,
            LoaiNganSachAI loaiNganSach,
            PhuongAnTotNhat ketQua
    ) {

        // Nếu đã đủ số lượng khách
        if (tongNguoiLon >= nguoiLonCan
                && tongTreEm >= treEmCan) {

            if (kiemTraNganSach(
                    phongDangChon,
                    tongTien,
                    coNgay,
                    nganSach,
                    loaiNganSach
            )) {

                if (totHon(tongTien, phongDangChon.size(), ketQua)) {

                    ketQua.danhSachPhong =
                            new ArrayList<>(phongDangChon);

                    ketQua.tongTien = tongTien;
                }
            }

            return;
        }

        // Đã duyệt hết phòng
        if (viTri >= danhSachPhong.size()) {
            return;
        }

        // Nếu tổng tiền đã lớn hơn phương án tốt nhất
        if (coNgay
                && ketQua.tongTien != null
                && tongTien.compareTo(ketQua.tongTien) > 0) {
            return;
        }

        AIPhongUngVien phong = danhSachPhong.get(viTri);

        // Trường hợp 1: Chọn phòng hiện tại
        phongDangChon.add(phong);

        BigDecimal tienMoi = tongTien;

        if (coNgay) {
            tienMoi = tienMoi.add(phong.getTongTien());
        }

        timKiemToHopPhong(
                danhSachPhong,
                viTri + 1,
                phongDangChon,
                tongNguoiLon + phong.getSucChuaNguoiLon(),
                tongTreEm + phong.getSucChuaTreEm(),
                tienMoi,
                nguoiLonCan,
                treEmCan,
                coNgay,
                nganSach,
                loaiNganSach,
                ketQua
        );

        // Bỏ phòng vừa chọn
        phongDangChon.remove(phongDangChon.size() - 1);

        // Trường hợp 2: Không chọn phòng hiện tại
        timKiemToHopPhong(
                danhSachPhong,
                viTri + 1,
                phongDangChon,
                tongNguoiLon,
                tongTreEm,
                tongTien,
                nguoiLonCan,
                treEmCan,
                coNgay,
                nganSach,
                loaiNganSach,
                ketQua
        );
    }

    // Kiểm tra ngân sách
    private boolean kiemTraNganSach(
            List<AIPhongUngVien> danhSachPhong,
            BigDecimal tongTien,
            boolean coNgay,
            BigDecimal nganSach,
            LoaiNganSachAI loaiNganSach
    ) {

        if (nganSach == null) {
            return true;
        }

        if (loaiNganSach == null) {
            return false;
        }

        // Ngân sách cho toàn bộ chuyến đi
        if (loaiNganSach == LoaiNganSachAI.TOAN_BO_CHUYEN_DI) {

            if (!coNgay) {
                return false;
            }

            return tongTien.compareTo(nganSach) <= 0;
        }
        // Ngân sách cho mỗi đêm
        if (loaiNganSach == LoaiNganSachAI.THEO_DEM) {

            if (danhSachPhong.isEmpty()) {
                return false;
            }

            Map<LocalDate, BigDecimal> giaTheoNgay =
                    danhSachPhong.get(0).getGiaTheoNgay();

            for (LocalDate ngay : giaTheoNgay.keySet()) {

                BigDecimal tongGiaTrongNgay = BigDecimal.ZERO;

                for (AIPhongUngVien phong : danhSachPhong) {

                    BigDecimal gia = phong.getGiaTheoNgay()
                            .getOrDefault(ngay, BigDecimal.ZERO);

                    tongGiaTrongNgay =
                            tongGiaTrongNgay.add(gia);
                }

                if (tongGiaTrongNgay.compareTo(nganSach) > 0) {
                    return false;
                }
            }

            return true;
        }

        return false;
    }

    private boolean totHon(
            BigDecimal tongTien,
            int soLuongPhong,
            PhuongAnTotNhat ketQua
    ) {

        if (ketQua.danhSachPhong.isEmpty()) {
            return true;
        }

        int soSanh = tongTien.compareTo(ketQua.tongTien);

        // Tổng tiền thấp hơn
        if (soSanh < 0) {
            return true;
        }


        return soSanh == 0
                && soLuongPhong < ketQua.danhSachPhong.size();
    }

    private static class PhuongAnTotNhat {

        private List<AIPhongUngVien> danhSachPhong =
                new ArrayList<>();

        private BigDecimal tongTien;
    }
}