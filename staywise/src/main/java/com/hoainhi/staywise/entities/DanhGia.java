package com.hoainhi.staywise.entities;

import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "danhgia")
public class DanhGia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maDanhGia")
    private Long id;

    // Người dùng viết đánh giá
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maNguoiDung", nullable = false)
    private NguoiDung nguoiDung;

    // HomeStay được đánh giá
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "maHomeStay", nullable = false)
    private HomeStay homeStay;

    // Đơn đặt phòng dùng để đánh giá
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "maDatPhong",
            unique = true
    )
    private DatPhong datPhong;

    @Column(name = "soSao", nullable = false)
    private int soSao;

    @Column(name = "noiDung", columnDefinition = "TEXT")
    private String noiDung;

    @Column(name = "ngayDanhGia")
    private LocalDateTime ngayDanhGia;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai")
    private TrangThaiDanhGia trangThaiDanhGia;

}
