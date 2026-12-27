package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
public class LichSuThanhToanDTO {
    private Long maThanhToan;
    private Long maDatPhong;
    private String maGiaoDich;
    private String phuongThuc;
    private BigDecimal soTien;
    private LocalDateTime ngayThanhToan;
    private TrangThaiThanhToan trangThaiThanhToan;

    private Long maHomeStay;
    private String tenHomeStay;
    private Long maPhong;
    private String tenPhong;
    private String tenKhachHang;
    private LocalDateTime ngayNhanPhong;
    private LocalDateTime ngayTraPhong;
    private LocalDateTime ngayDat;
}
