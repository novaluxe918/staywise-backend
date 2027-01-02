package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PayOSPaymentResponse {
    private Long maDatPhong;
    private List<Long> maDatPhongs;
    private Long orderCode;
    private String paymentLinkId;
    private String checkoutUrl;
    private String qrCode;
    private String vietQrUrl;
    private String bankBin;
    private String accountNumber;
    private String accountName;
    private String description;
    private BigDecimal amount;
    private String payosStatus;
    private TrangThaiThanhToan trangThaiThanhToan;
    private TrangThaiDatPhong trangThaiDatPhong;
    private LocalDateTime hanThanhToan;
    private LocalDateTime ngayThanhToan;
    private String maGiaoDich;
}
