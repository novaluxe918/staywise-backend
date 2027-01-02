package com.hoainhi.staywise.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import jakarta.persistence.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "thanhtoan")
public class ThanhToan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maThanhToan")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "maDatPhong", nullable = false)
    @JsonIgnore
    private DatPhong datPhong;

    @Column(name = "maGiaoDich")
    private String maGiaoDich;

    @Column(name = "phuongThuc")
    private String phuongThuc;

    @Column(name = "soTien", precision = 15, scale = 2)
    private BigDecimal soTien;

    @Column(name = "ngayThanhToan")
    private LocalDateTime ngayThanhToan;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangthai")
    private TrangThaiThanhToan trangThaiThanhToan;

    @Column(name = "ma_don_payos")
    private Long maDonPayOS;

    @Column(name = "ma_link_thanh_toan")
    private String maLinkThanhToan;

    @Column(name = "duong_dan_thanh_toan", length = 500)
    private String duongDanThanhToan;

    @Column(name = "ma_qr", columnDefinition = "TEXT")
    private String maQr;

    @Column(name = "ma_ngan_hang")
    private String maNganHang;

    @Column(name = "so_tai_khoan")
    private String soTaiKhoan;

    @Column(name = "ten_chu_tai_khoan")
    private String tenChuTaiKhoan;

    @Column(name = "noi_dung_chuyen_khoan")
    private String noiDungChuyenKhoan;

}
