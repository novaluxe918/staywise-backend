package com.hoainhi.staywise.entities;

import com.hoainhi.staywise.enums.LoaiGiam;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "khuyenMaiPhong")
public class KhuyenMaiPhong {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maKMPhong")
    private Long id;

    @Column(name = "tenKhuyenMai", nullable = false)
    private String tenKhuyenMai;

    @Enumerated(EnumType.STRING)
    @Column(name = "loaiGiam", nullable = false)
    private LoaiGiam loaiGiam;

    @Column(name = "giaTriGiam", precision = 15, scale = 2, nullable = false)
    private BigDecimal giaTriGiam;

    @Column(name = "ngayBatDau", nullable = false)
    private LocalDateTime ngayBatDau;

    @Column(name = "ngayKetThuc", nullable = false)
    private LocalDateTime ngayKetThuc;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai", nullable = false)
    private TrangThaiKhuyenMai trangThaiKhuyenMai;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maPhong", nullable = false)
    private Phong phong;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiTao", nullable = false)
    private NguoiDung nguoiTao;

    @Column(name = "lyDoKiemDuyet", length = 500)
    private String lyDoKiemDuyet;

    @Column(name = "ngayKiemDuyet")
    private LocalDateTime ngayKiemDuyet;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiKiemDuyet")
    private NguoiDung nguoiKiemDuyet;
}