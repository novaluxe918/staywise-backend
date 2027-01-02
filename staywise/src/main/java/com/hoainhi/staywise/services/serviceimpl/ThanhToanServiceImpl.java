package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.LichSuThanhToanDTO;
import com.hoainhi.staywise.dtos.PayOSPaymentResponse;
import com.hoainhi.staywise.dtos.TaoLinkPayOSRequest;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import com.hoainhi.staywise.services.PayOSService;
import com.hoainhi.staywise.services.ThanhToanService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;

@Slf4j
@Service
@RequiredArgsConstructor
public class ThanhToanServiceImpl implements ThanhToanService {

    private static final AtomicLong LAST_ORDER_CODE = new AtomicLong(0);

    private final ThanhToanRepository thanhToanRepository;
    private final DatPhongRepository datPhongRepository;
    private final NguoiDungRepository nguoiDungRepository;
    private final PayOSService payOSService;

    @Value("${app.frontend-url:http://localhost:5173}")
    private String frontendUrl;

    @Override
    public List<LichSuThanhToanDTO> layLichSuThanhToanTheoHomeStay(
            Long homeStayId,
            Long ownerId,
            TrangThaiThanhToan trangThai
    ) {
        List<ThanhToan> danhSach = thanhToanRepository
                .findLichSuThanhToanByHomeStay(homeStayId, ownerId, trangThai);

        return danhSach.stream().map(tt -> {
            DatPhong dp = tt.getDatPhong();
            Phong phong = dp.getPhong();
            HomeStay homeStay = phong.getHomeStay();
            NguoiDung khach = dp.getNguoiDung();

            return LichSuThanhToanDTO.builder()
                    .maThanhToan(tt.getId())
                    .maDatPhong(dp.getId())
                    .maGiaoDich(tt.getMaGiaoDich())
                    .phuongThuc(tt.getPhuongThuc())
                    .soTien(tt.getSoTien())
                    .ngayThanhToan(tt.getNgayThanhToan())
                    .trangThaiThanhToan(tt.getTrangThaiThanhToan())
                    .maHomeStay(homeStay.getId())
                    .tenHomeStay(homeStay.getTenHomeStay())
                    .maPhong(phong.getId())
                    .tenPhong(phong.getTenPhong())
                    .tenKhachHang(khach.getHoTen())
                    .ngayNhanPhong(dp.getNgayNhanPhong())
                    .ngayTraPhong(dp.getNgayTraPhong())
                    .ngayDat(dp.getNgayDat())
                    .build();
        }).toList();
    }

    @Override
    @Transactional
    public PayOSPaymentResponse taoHoacLayLinkPayOS(TaoLinkPayOSRequest request, String userEmail) {
        if (request == null || request.getMaDatPhongs() == null || request.getMaDatPhongs().isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Thiếu danh sách mã đặt phòng");
        }

        List<Long> maDatPhongs = request.getMaDatPhongs().stream()
                .filter(Objects::nonNull)
                .distinct()
                .sorted()
                .toList();

        if (maDatPhongs.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Danh sách mã đặt phòng không hợp lệ");
        }

        NguoiDung user = nguoiDungRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        List<ThanhToan> danhSachThanhToan = new ArrayList<>();
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime minHanThanhToan = null;

        for (Long maDatPhong : maDatPhongs) {
            DatPhong dp = datPhongRepository.findById(maDatPhong)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng #" + maDatPhong
                    ));

            if (!Objects.equals(dp.getNguoiDung().getId(), user.getId())) {
                throw new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Bạn không có quyền thanh toán đơn #" + maDatPhong
                );
            }

            ThanhToan tt = thanhToanRepository.findByDatPhongIdForUpdate(maDatPhong)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Không tìm thấy thông tin thanh toán cho đơn #" + maDatPhong
                    ));

            if (dp.getHanThanhToan() != null) {
                if (minHanThanhToan == null || dp.getHanThanhToan().isBefore(minHanThanhToan)) {
                    minHanThanhToan = dp.getHanThanhToan();
                }
            }

            danhSachThanhToan.add(tt);
        }

        boolean tatCaDaThanhToan = danhSachThanhToan.stream()
                .allMatch(tt -> tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN);
        if (tatCaDaThanhToan) {
            return buildResponseFromGroup(danhSachThanhToan, "PAID");
        }

        for (ThanhToan tt : danhSachThanhToan) {
            DatPhong dp = tt.getDatPhong();
            if (dp.getTrangThaiDatPhong() != TrangThaiDatPhong.CHO_XAC_NHAN) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Đơn đặt phòng #" + dp.getId() + " không ở trạng thái chờ thanh toán"
                );
            }
            if (dp.getHanThanhToan() != null && now.isAfter(dp.getHanThanhToan())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Đơn đặt phòng #" + dp.getId() + " đã hết hạn giữ chỗ (5 phút)"
                );
            }
        }

        // Tái sử dụng link payOS đã tạo nếu cùng nhóm đơn, chưa hết hạn và payOS vẫn đang PENDING
        Long existingOrderCode = danhSachThanhToan.get(0).getMaDonPayOS();
        boolean cungOrderCode = existingOrderCode != null && danhSachThanhToan.stream()
                .allMatch(tt -> existingOrderCode.equals(tt.getMaDonPayOS())
                        && tt.getDuongDanThanhToan() != null && !tt.getDuongDanThanhToan().isBlank());
        if (cungOrderCode) {
            List<ThanhToan> groupInDb = thanhToanRepository.findByMaDonPayOS(existingOrderCode);
            if (groupInDb.size() == danhSachThanhToan.size()) {
                Optional<PayOSService.PayOSLinkData> remoteOpt =
                        payOSService.layThongTinLinkThanhToan(existingOrderCode);
                if (remoteOpt.isPresent()) {
                    String remoteStatus = remoteOpt.get().getStatus();
                    if ("PAID".equalsIgnoreCase(remoteStatus)) {
                        hoanTatThanhToanTheoOrderCode(
                                existingOrderCode,
                                remoteOpt.get().getAmountPaid() != null ? remoteOpt.get().getAmountPaid() : remoteOpt.get().getAmount(),
                                remoteOpt.get().getReference()
                        );
                        return buildResponseFromGroup(thanhToanRepository.findByMaDonPayOS(existingOrderCode), "PAID");
                    }
                    if ("PENDING".equalsIgnoreCase(remoteStatus)) {
                        return buildResponseFromGroup(danhSachThanhToan, "PENDING");
                    }
                    // Nếu link cũ đã CANCELLED / EXPIRED trên payOS -> tạo link mới bên dưới
                    log.info("Link payOS cũ orderCode={} có trạng thái {}, sẽ tạo link mới", existingOrderCode, remoteStatus);
                } else {
                    // Không liên hệ được payOS để kiểm tra trạng thái -> tái sử dụng link cũ tạm thời
                    return buildResponseFromGroup(danhSachThanhToan, "PENDING");
                }
            }
        }

        BigDecimal tongTien = danhSachThanhToan.stream()
                .map(tt -> tt.getSoTien() != null ? tt.getSoTien() : tt.getDatPhong().getTongTien())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long amount = tongTien.setScale(0, RoundingMode.HALF_UP).longValue();
        if (amount <= 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Số tiền thanh toán phải lớn hơn 0");
        }

        long firstMaDatPhong = maDatPhongs.get(0);
        long nowMs = System.currentTimeMillis();
        long orderCode = LAST_ORDER_CODE.updateAndGet(prev -> Math.max(nowMs, prev + 1));
        String description = "STAYWISE " + firstMaDatPhong;
        if (description.length() > 25) {
            description = description.substring(0, 25);
        }

        String defaultUrl = frontendUrl + "/thanh-toan/" + firstMaDatPhong;
        String returnUrl = isValidHttpUrl(request.getReturnUrl()) ? request.getReturnUrl().trim() : defaultUrl;
        String cancelUrl = isValidHttpUrl(request.getCancelUrl()) ? request.getCancelUrl().trim() : defaultUrl;

        Long expiredAt = null;
        if (minHanThanhToan != null) {
            long candidate = minHanThanhToan.atZone(ZoneId.systemDefault()).toEpochSecond();
            long nowEpoch = now.atZone(ZoneId.systemDefault()).toEpochSecond();
            if (candidate > nowEpoch + 60) {
                expiredAt = candidate;
            }
        }

        PayOSService.PayOSLinkData linkData = payOSService.taoLinkThanhToan(
                orderCode,
                amount,
                description,
                returnUrl,
                cancelUrl,
                expiredAt
        );

        for (ThanhToan tt : danhSachThanhToan) {
            tt.setMaDonPayOS(linkData.getOrderCode() != null ? linkData.getOrderCode() : orderCode);
            tt.setMaLinkThanhToan(linkData.getPaymentLinkId());
            tt.setDuongDanThanhToan(linkData.getCheckoutUrl());
            tt.setMaQr(linkData.getQrCode());
            tt.setMaNganHang(linkData.getBankBin());
            tt.setSoTaiKhoan(linkData.getAccountNumber());
            tt.setTenChuTaiKhoan(linkData.getAccountName());
            tt.setNoiDungChuyenKhoan(linkData.getDescription() != null ? linkData.getDescription() : description);
            tt.setPhuongThuc("PAYOS_VIETQR");
        }
        thanhToanRepository.saveAll(danhSachThanhToan);

        return buildResponseFromGroup(danhSachThanhToan, linkData.getStatus());
    }

    @Override
    @Transactional
    public PayOSPaymentResponse layTrangThaiThanhToan(Long maDatPhong, String userEmail) {
        NguoiDung user = nguoiDungRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        DatPhong dp = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng #" + maDatPhong
                ));

        boolean isKhach = Objects.equals(dp.getNguoiDung().getId(), user.getId());
        boolean isOwner = dp.getPhong() != null
                && dp.getPhong().getHomeStay() != null
                && dp.getPhong().getHomeStay().getNguoiDung() != null
                && Objects.equals(dp.getPhong().getHomeStay().getNguoiDung().getId(), user.getId());
        boolean isAdmin = user.getVaiTro() == VaiTro.ADMIN;

        if (!isKhach && !isOwner && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Bạn không có quyền xem đơn đặt phòng này");
        }

        ThanhToan tt = thanhToanRepository.findByDatPhongId(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy thông tin thanh toán"
                ));

        List<ThanhToan> group = (tt.getMaDonPayOS() != null)
                ? thanhToanRepository.findByMaDonPayOS(tt.getMaDonPayOS())
                : List.of(tt);

        String payosStatus = null;
        boolean conChoThanhToan = group.stream()
                .anyMatch(item -> item.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN);

        // Đồng bộ chủ động từ payOS (hữu ích khi test local chưa mở ngrok cho webhook)
        if (conChoThanhToan && tt.getMaDonPayOS() != null) {
            Optional<PayOSService.PayOSLinkData> linkOpt =
                    payOSService.layThongTinLinkThanhToan(tt.getMaDonPayOS());
            if (linkOpt.isPresent()) {
                PayOSService.PayOSLinkData linkData = linkOpt.get();
                payosStatus = linkData.getStatus();
                if ("PAID".equalsIgnoreCase(payosStatus)) {
                    hoanTatThanhToanTheoOrderCode(
                            tt.getMaDonPayOS(),
                            linkData.getAmountPaid() != null ? linkData.getAmountPaid() : linkData.getAmount(),
                            linkData.getReference()
                    );
                    group = thanhToanRepository.findByMaDonPayOS(tt.getMaDonPayOS());
                }
            }
        }

        return buildResponseFromGroup(group, payosStatus);
    }

    @Override
    @Transactional
    public void xuLyWebhookPayOS(Map<String, Object> payload) {
        if (payload == null) {
            throw new IllegalArgumentException("Payload webhook rỗng");
        }

        @SuppressWarnings("unchecked")
        Map<String, Object> data = (Map<String, Object>) payload.get("data");
        String signature = PayOSService.asString(payload.get("signature"));

        if (!payOSService.xacThucChuKyWebhook(data, signature)) {
            throw new IllegalArgumentException("Chữ ký webhook payOS không hợp lệ");
        }

        String code = PayOSService.asString(payload.get("code"));
        Boolean success = payload.get("success") instanceof Boolean b ? b : "00".equals(code);

        if (!Boolean.TRUE.equals(success) || !"00".equals(code)) {
            log.info("Bỏ qua webhook payOS không thành công: code={}, desc={}", code, payload.get("desc"));
            return;
        }

        Long orderCode = PayOSService.asLong(data.get("orderCode"));
        Long amount = PayOSService.asLong(data.get("amount"));
        String reference = PayOSService.asString(data.get("reference"));

        if (orderCode == null) {
            log.warn("Webhook payOS thiếu orderCode");
            return;
        }

        hoanTatThanhToanTheoOrderCode(orderCode, amount, reference);
    }

    @Transactional
    public void hoanTatThanhToanTheoOrderCode(Long orderCode, Long paidAmount, String reference) {
        List<ThanhToan> danhSach = thanhToanRepository.findByMaDonPayOSForUpdate(orderCode);
        if (danhSach.isEmpty()) {
            // Có thể là request test/ping xác thực webhook từ dashboard payOS (ví dụ orderCode=123)
            log.info("Không tìm thấy đơn thanh toán cho orderCode={} (có thể là test webhook payOS)", orderCode);
            return;
        }

        boolean tatCaDaXuLy = danhSach.stream().allMatch(tt ->
                tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN
                        || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN
                        || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_HOAN_TIEN
        );
        if (tatCaDaXuLy) {
            log.info("orderCode={} đã được xử lý thanh toán trước đó (idempotent)", orderCode);
            return;
        }

        BigDecimal expectedTotal = danhSach.stream()
                .map(tt -> tt.getSoTien() != null ? tt.getSoTien() : tt.getDatPhong().getTongTien())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long expectedLong = expectedTotal.setScale(0, RoundingMode.HALF_UP).longValue();
        if (paidAmount != null && paidAmount < expectedLong) {
            log.warn("Số tiền payOS trả về không đủ cho orderCode={}: nhận={}, cần={}",
                    orderCode, paidAmount, expectedLong);
            return;
        }

        LocalDateTime now = LocalDateTime.now();
        String maGiaoDich = (reference != null && !reference.isBlank())
                ? reference.trim()
                : "PAYOS-" + orderCode;

        List<DatPhong> donCanCapNhat = new ArrayList<>();
        for (ThanhToan tt : danhSach) {
            if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN
                    || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN
                    || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_HOAN_TIEN) {
                continue;
            }

            DatPhong dp = tt.getDatPhong();
            tt.setNgayThanhToan(now);
            tt.setMaGiaoDich(maGiaoDich);
            tt.setPhuongThuc("PAYOS_VIETQR");

            if (dp.getTrangThaiDatPhong() == TrangThaiDatPhong.DA_HUY) {
                // Khách chuyển tiền muộn sau khi đơn đã hủy -> đánh dấu Chờ hoàn tiền 100%
                tt.setTrangThaiThanhToan(TrangThaiThanhToan.CHO_HOAN_TIEN);
                tt.setPhanTramHoan(100);
                tt.setSoTienHoan(tt.getSoTien() != null ? tt.getSoTien() : dp.getTongTien());
                log.warn("Nhận thanh toán payOS cho đơn ĐÃ HỦY #{} (orderCode={}), chuyển sang CHO_HOAN_TIEN (100%)",
                        dp.getId(), orderCode);
            } else {
                tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
                if (dp.getTrangThaiDatPhong() == TrangThaiDatPhong.CHO_XAC_NHAN) {
                    dp.setHanXacNhan(now.plusMinutes(5));
                }
            }
            dp.setNgayCapNhat(now);
            donCanCapNhat.add(dp);
        }

        thanhToanRepository.saveAll(danhSach);
        if (!donCanCapNhat.isEmpty()) {
            datPhongRepository.saveAll(donCanCapNhat);
        }
        log.info("Đã xác nhận thanh toán thành công qua payOS cho orderCode={}, maGiaoDich={}", orderCode, maGiaoDich);
    }

    private PayOSPaymentResponse buildResponseFromGroup(List<ThanhToan> group, String payosStatus) {
        ThanhToan first = group.get(0);
        DatPhong firstDp = first.getDatPhong();

        BigDecimal totalAmount = group.stream()
                .map(tt -> tt.getSoTien() != null ? tt.getSoTien() : tt.getDatPhong().getTongTien())
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Long> maDatPhongs = group.stream()
                .map(tt -> tt.getDatPhong().getId())
                .sorted()
                .toList();

        LocalDateTime minHanThanhToan = group.stream()
                .map(tt -> tt.getDatPhong().getHanThanhToan())
                .filter(Objects::nonNull)
                .min(LocalDateTime::compareTo)
                .orElse(null);

        String vietQrUrl = payOSService.buildVietQrUrl(
                first.getMaNganHang(),
                first.getSoTaiKhoan(),
                first.getTenChuTaiKhoan(),
                totalAmount,
                first.getNoiDungChuyenKhoan()
        );

        String status = payosStatus;
        if (status == null) {
            status = (first.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN)
                    ? "PAID"
                    : "PENDING";
        }

        return PayOSPaymentResponse.builder()
                .maDatPhong(firstDp.getId())
                .maDatPhongs(maDatPhongs)
                .orderCode(first.getMaDonPayOS())
                .paymentLinkId(first.getMaLinkThanhToan())
                .checkoutUrl(first.getDuongDanThanhToan())
                .qrCode(first.getMaQr())
                .vietQrUrl(vietQrUrl)
                .bankBin(first.getMaNganHang())
                .accountNumber(first.getSoTaiKhoan())
                .accountName(first.getTenChuTaiKhoan())
                .description(first.getNoiDungChuyenKhoan())
                .amount(totalAmount)
                .payosStatus(status)
                .trangThaiThanhToan(first.getTrangThaiThanhToan())
                .trangThaiDatPhong(firstDp.getTrangThaiDatPhong())
                .hanThanhToan(minHanThanhToan)
                .ngayThanhToan(first.getNgayThanhToan())
                .maGiaoDich(first.getMaGiaoDich())
                .build();
    }

    private boolean isValidHttpUrl(String url) {
        if (url == null || url.isBlank()) return false;
        String lower = url.trim().toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://");
    }
}
