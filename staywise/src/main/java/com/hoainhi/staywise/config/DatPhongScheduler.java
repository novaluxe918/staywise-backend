package com.hoainhi.staywise.config;

import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.ThanhToan;
import com.hoainhi.staywise.enums.NguoiHuy;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import com.hoainhi.staywise.services.PayOSService;
import com.hoainhi.staywise.services.ThongBaoService;
import com.hoainhi.staywise.services.serviceimpl.ThanhToanServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Component
@RequiredArgsConstructor
public class DatPhongScheduler {

    private final DatPhongRepository datPhongRepository;
    private final ThanhToanRepository thanhToanRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final ThongBaoService thongBaoService;
    private final PayOSService payOSService;
    private final ThanhToanServiceImpl thanhToanService;

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void huyDonQuaHanThanhToan() {
        LocalDateTime now = LocalDateTime.now();
        List<DatPhong> donQuaHan = datPhongRepository.findDonQuaHanThanhToan(
                TrangThaiDatPhong.CHO_XAC_NHAN,
                TrangThaiThanhToan.CHO_THANH_TOAN,
                now
        );

        if (donQuaHan.isEmpty()) return;

        Set<Long> orderCodesDaKiemTraPaid = new HashSet<>();
        Set<Long> orderCodesCanHuy = new HashSet<>();

        for (DatPhong dp : donQuaHan) {
            if (dp.getThanhToans() == null || dp.getThanhToans().isEmpty()) {
                continue;
            }

            boolean daThanhToan = dp.getThanhToans().stream()
                    .anyMatch(tt -> tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN);
            if (daThanhToan) {
                continue;
            }

            // Kiểm tra lại với payOS trước khi hủy để tránh hủy nhầm đơn khách vừa chuyển khoản sát giờ
            boolean vuaThanhToanTrenPayOS = false;
            for (ThanhToan tt : dp.getThanhToans()) {
                Long maDonPayOS = tt.getMaDonPayOS();
                if (maDonPayOS == null) continue;

                if (orderCodesDaKiemTraPaid.contains(maDonPayOS)) {
                    vuaThanhToanTrenPayOS = true;
                    continue;
                }

                Optional<PayOSService.PayOSLinkData> linkOpt =
                        payOSService.layThongTinLinkThanhToan(maDonPayOS);
                if (linkOpt.isPresent() && "PAID".equalsIgnoreCase(linkOpt.get().getStatus())) {
                    PayOSService.PayOSLinkData linkData = linkOpt.get();
                    thanhToanService.hoanTatThanhToanTheoOrderCode(
                            maDonPayOS,
                            linkData.getAmountPaid() != null ? linkData.getAmountPaid() : linkData.getAmount(),
                            linkData.getReference()
                    );
                    orderCodesDaKiemTraPaid.add(maDonPayOS);
                    vuaThanhToanTrenPayOS = true;
                }
            }

            if (vuaThanhToanTrenPayOS) {
                log.info("Bỏ qua tự hủy đơn #{} vì payOS báo đã thanh toán (PAID)", dp.getId());
                continue;
            }

            dp.setTrangThaiDatPhong(TrangThaiDatPhong.DA_HUY);
            dp.setNgayCapNhat(now);
            dp.setLyDoHuy("Tự động hủy do quá hạn thanh toán (5 phút)");
            dp.setNguoiHuy(NguoiHuy.HE_THONG);
            dp.setHanThanhToan(null);

            for (ThanhToan tt : dp.getThanhToans()) {
                if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN) {
                    tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HUY);
                    if (tt.getMaDonPayOS() != null) {
                        orderCodesCanHuy.add(tt.getMaDonPayOS());
                        tt.setMaDonPayOS(null);
                        tt.setMaLinkThanhToan(null);
                        tt.setDuongDanThanhToan(null);
                        tt.setMaQr(null);
                        tt.setMaNganHang(null);
                        tt.setSoTaiKhoan(null);
                        tt.setTenChuTaiKhoan(null);
                        tt.setNoiDungChuyenKhoan(null);
                    }
                }
            }

            thanhToanRepository.saveAll(dp.getThanhToans());
            datPhongRepository.save(dp);

            thongBaoService.taoThongBao(
                    dp.getNguoiDung(),
                    "Đơn #" + dp.getId() + " (" + dp.getPhong().getTenPhong()
                            + ") đã tự động hủy do quá hạn thanh toán 5 phút.",
                    "/lich-su"
            );
        }

        for (Long orderCode : orderCodesCanHuy) {
            if (!orderCodesDaKiemTraPaid.contains(orderCode)) {
                payOSService.huyLinkThanhToan(orderCode, "Tự động hủy do quá hạn thanh toán 5 phút");
            }
        }
    }

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void huyDonQuaHanXacNhan() {
        LocalDateTime now = LocalDateTime.now();
        List<DatPhong> donQuaHan = datPhongRepository.findDonQuaHanXacNhan(
                TrangThaiDatPhong.CHO_XAC_NHAN,
                TrangThaiThanhToan.DA_THANH_TOAN,
                now
        );

        if (donQuaHan.isEmpty()) return;

        List<NguoiDung> admins = nguoiDungRepository.findByVaiTroIn(
                List.of(VaiTro.ADMIN)
        );

        for (DatPhong dp : donQuaHan) {
            dp.setTrangThaiDatPhong(TrangThaiDatPhong.DA_HUY);
            dp.setNgayCapNhat(now);
            dp.setLyDoHuy("Tự động hủy do chủ nhà quá hạn xác nhận");
            dp.setNguoiHuy(NguoiHuy.HE_THONG);
            dp.setHanXacNhan(null);

            BigDecimal tongHoan = BigDecimal.ZERO;
            boolean coHoanTien = false;

            if (dp.getThanhToans() != null && !dp.getThanhToans().isEmpty()) {
                for (ThanhToan tt : dp.getThanhToans()) {
                    if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
                        BigDecimal goc = tt.getSoTien() != null ? tt.getSoTien() : dp.getTongTien();
                        tt.setTrangThaiThanhToan(TrangThaiThanhToan.CHO_HOAN_TIEN);
                        tt.setPhanTramHoan(100);
                        tt.setSoTienHoan(goc);
                        tongHoan = tongHoan.add(goc);
                        coHoanTien = true;
                    }
                }
                thanhToanRepository.saveAll(dp.getThanhToans());
            }

            if (coHoanTien) {
                thongBaoService.taoThongBao(
                        dp.getNguoiDung(),
                        "Đơn #" + dp.getId()
                                + " đã tự động hủy do chủ nhà quá hạn xác nhận. Bạn được hoàn 100% ("
                                + String.format("%,.0fđ", tongHoan)
                                + "). Vui lòng vào Lịch sử đặt phòng để cập nhật STK nhận hoàn tiền.",
                        "/lich-su"
                );
                for (NguoiDung admin : admins) {
                    thongBaoService.taoThongBao(
                            admin,
                            "Đơn #" + dp.getId() + " tự động hủy quá hạn xác nhận — chờ hoàn 100% ("
                                    + String.format("%,.0fđ", tongHoan) + ").",
                            "/admin/hoan-tien"
                    );
                }
            }
        }

        datPhongRepository.saveAll(donQuaHan);
    }

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void hoanTatDonDaTraPhong() {
        List<DatPhong> donCanHoanTat = datPhongRepository.findDonDaQuaNgayTraPhong(
                TrangThaiDatPhong.DA_XAC_NHAN,
                LocalDate.now().atStartOfDay()
        );

        if (donCanHoanTat.isEmpty()) return;

        LocalDateTime now = LocalDateTime.now();
        for (DatPhong dp : donCanHoanTat) {
            dp.setTrangThaiDatPhong(TrangThaiDatPhong.HOAN_TAT);
            dp.setNgayCapNhat(now);
        }

        datPhongRepository.saveAll(donCanHoanTat);
    }
}
