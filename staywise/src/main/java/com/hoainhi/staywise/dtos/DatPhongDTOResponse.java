package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.NguoiHuy;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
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
public class DatPhongDTOResponse {
    private Long maDatPhong;
    private Long maNguoiDung;
    private Long maPhong;
    private LocalDateTime ngayNhanPhong;
    private LocalDateTime ngayTraPhong;
    private LocalDateTime ngayDat;
    private BigDecimal tongTien;
    private String ghiChu;
    private TrangThaiDatPhong trangThaiDatPhong;
    private String message;
    private String tenNguoiDung;

    private String tenPhong;
    private String tenHomeStay;
    private LocalDateTime hanThanhToan;
    private LocalDateTime hanXacNhan;
    private String lyDoHuy;

    private TrangThaiThanhToan trangThaiThanhToan;
    private String sdtChuHomeStay;
    private boolean daDanhGia;

    private NguoiHuy nguoiHuy;
    private Integer phanTramHoan;
    private BigDecimal soTienHoan;
    private String nganHangHoan;
    private String soTaiKhoanHoan;
    private String tenChuTaiKhoanHoan;
    private String maGiaoDichHoan;
    private LocalDateTime ngayHoanTien;

}
