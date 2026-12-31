package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.CoCauDonDTO;
import com.hoainhi.staywise.dtos.DoanhThuThangDTO;
import com.hoainhi.staywise.dtos.ThongKeOwnerDTO;
import com.hoainhi.staywise.dtos.TopPhongDTO;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.ThongKeOwnerService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ThongKeOwnerServiceImpl implements ThongKeOwnerService {
    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private ThanhToanRepository thanhToanRepository;

    @Autowired
    private DatPhongRepository datPhongRepository;

    private final AIService aiService;

    @Override
    public ThongKeOwnerDTO getThongKeOwner(Long homeStayId, int nam, Long currentUserId) {
        HomeStay homeStay = homeStayRepository.findById(homeStayId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy homestay"));

        if (!homeStay.getNguoiDung().getId().equals(currentUserId)) {
            throw new RuntimeException("Bạn không có quyền xem thống kê homestay này");
        }


        BigDecimal doanhThuThucNhan = thanhToanRepository.tinhTongTienTheoTrangThai(
                homeStayId, TrangThaiThanhToan.DA_THANH_TOAN, nam);
        BigDecimal tienDaHoan = thanhToanRepository.tinhTongTienTheoTrangThai(
                homeStayId, TrangThaiThanhToan.DA_HOAN_TIEN, nam);

        List<Object[]> rawTrangThai = datPhongRepository.thongKeTrangThaiDon(homeStayId, nam);
        List<CoCauDonDTO> coCauDon = new ArrayList<>();
        long tongSoDon = 0;
        long soDonHuy = 0;

        for (Object[] row : rawTrangThai) {
            TrangThaiDatPhong tt = (TrangThaiDatPhong) row[0];
            long sl = ((Number) row[1]).longValue();
            tongSoDon += sl;
            if (tt == TrangThaiDatPhong.DA_HUY) {
                soDonHuy += sl;
            }
            coCauDon.add(new CoCauDonDTO(tt.name(), sl));
        }
        double tyLeHuy = tongSoDon > 0 ? Math.round((soDonHuy * 1000.0) / tongSoDon) / 10.0 : 0.0;


        List<DoanhThuThangDTO> doanhThuThang = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            doanhThuThang.add(new DoanhThuThangDTO(i, BigDecimal.ZERO));
        }
        for (Object[] row : thanhToanRepository.thongKeDoanhThuTheoThang(
                homeStayId, TrangThaiThanhToan.DA_THANH_TOAN, nam)) {
            int thang = ((Number) row[0]).intValue();
            BigDecimal tong = (BigDecimal) row[1];
            doanhThuThang.get(thang - 1).setDoanhThu(tong);
        }

        List<TopPhongDTO> topPhong = thanhToanRepository.topPhongDoanhThu(
                        homeStayId, TrangThaiThanhToan.DA_THANH_TOAN, nam)
                .stream()
                .limit(5)
                .map(row -> new TopPhongDTO(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        ((Number) row[2]).longValue(),
                        (BigDecimal) row[3]
                ))
                .toList();

        return ThongKeOwnerDTO.builder()
                .doanhThuThucNhan(doanhThuThucNhan)
                .tongSoDon(tongSoDon)
                .tienDaHoan(tienDaHoan)
                .tyLeHuy(tyLeHuy)
                .doanhThuTheoThang(doanhThuThang)
                .coCauTrangThaiDon(coCauDon)
                .topPhongDoanhThu(topPhong)
                .build();
    }

    public String phanTichDoanhThuBangAI(Long homeStayId, int nam, Long currentUserId) {
        ThongKeOwnerDTO data = getThongKeOwner(homeStayId, nam, currentUserId);

        String prompt = String.format("""
        Bạn là chuyên viên phân tích kinh doanh hỗ trợ chủ homestay trên nền tảng StayWise.
        Hãy dựa vào số liệu doanh thu năm %d dưới đây để viết bản tóm tắt ngắn gọn gồm 3-4 ý.

        Yêu cầu định dạng & giọng văn (bắt buộc):
        - KHÔNG chào hỏi, KHÔNG tự giới thiệu, đi thẳng vào nội dung phân tích.
        - KHÔNG sử dụng ký tự Markdown (*, **, #). Dùng dấu gạch ngang đầu dòng (-) cho từng ý.
        - Giọng văn khách quan, chuyên nghiệp, súc tích, bám sát số liệu (không dùng từ hoa mỹ).
        - Mỗi ý tối đa 1-2 câu, có dẫn chứng con số cụ thể.

        Số liệu:
        - Doanh thu thực nhận: %s VNĐ
        - Tổng số đơn đặt phòng: %d
        - Tổng tiền đã hoàn cho khách: %s VNĐ
        - Tỷ lệ hủy đơn: %.1f%%
        - Doanh thu theo 12 tháng: %s
        - Cơ cấu trạng thái đơn: %s
        - Top phòng doanh thu cao: %s

        Nội dung cần bám sát: hiệu quả doanh thu & tháng cao điểm/thấp điểm, đánh giá tỷ lệ hủy/hoàn tiền, phòng đang mang lại doanh thu tốt nhất và 1 đề xuất tối ưu ngắn gọn.
        """,
                nam,
                data.getDoanhThuThucNhan().toPlainString(),
                data.getTongSoDon(),
                data.getTienDaHoan().toPlainString(),
                data.getTyLeHuy(),
                data.getDoanhThuTheoThang().toString(),
                data.getCoCauTrangThaiDon().toString(),
                data.getTopPhongDoanhThu().toString()
        );

        try {
            return aiService.askAi(prompt);
        } catch (Exception e) {
            return "Không thể phân tích bằng AI lúc này: " + e.getMessage();
        }
    }
}
