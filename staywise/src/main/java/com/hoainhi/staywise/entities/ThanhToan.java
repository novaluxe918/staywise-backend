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

    @Column(name = "order_code")
    private Long orderCode;

    @Column(name = "payment_link_id")
    private String paymentLinkId;

    @Column(name = "checkout_url", length = 500)
    private String checkoutUrl;

    @Column(name = "qr_code", columnDefinition = "TEXT")
    private String qrCode;

    @Column(name = "bank_bin")
    private String bankBin;

    @Column(name = "account_number")
    private String accountNumber;

    @Column(name = "account_name")
    private String accountName;

    @Column(name = "noi_dung_chuyen_khoan")
    private String noiDungChuyenKhoan;

}
