package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.NguoiHuy;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class YeuCauHoanTienResponse {
    private Long maThanhToan;
    private Long maDatPhong;
    private Long maHomeStay;
    private String tenHomeStay;
    private String tenPhong;
    private String tenKhachHang;
    private String emailKhachHang;
    private String sdtKhachHang;
    private BigDecimal soTienDaThanhToan;
    private Integer phanTramHoan;
    private BigDecimal soTienHoan;
    private NguoiHuy nguoiHuy;
    private String lyDoHuy;
    private String nganHangHoan;
    private String soTaiKhoanHoan;
    private String tenChuTaiKhoanHoan;
    private String vietQrHoanTienUrl;
    private String maGiaoDichGoc;
    private String maGiaoDichHoan;
    private LocalDateTime ngayCapNhatDon;
    private LocalDateTime ngayHoanTien;
    private TrangThaiThanhToan trangThaiThanhToan;
}
