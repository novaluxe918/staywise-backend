package com.hoainhi.staywise.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hoainhi.staywise.enums.LoaiPhong;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "phong")
public class Phong {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "maPhong")
    private Long id;

    @ManyToOne
    @JoinColumn(name = "maHomeStay", nullable = false)
    @JsonIgnore
    private HomeStay homeStay;

    @Column(name = "tenphong", columnDefinition = "varchar(100) ")
    private String tenPhong;

    @Enumerated(EnumType.STRING)
    @Column(name="loaiphong",nullable = false)
    private LoaiPhong loaiPhong;

    @Column(name = "moTa")
    private String moTa;


    @Column(name = "dientich", precision = 6, scale = 2)
    private BigDecimal dienTich;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangthai", nullable = false)
    private TrangThaiPhong trangThaiPhong;

    @Column(name = "ngaytao")
    private LocalDateTime ngayTao;

    @OneToMany(mappedBy = "phong", cascade = CascadeType.ALL,
            orphanRemoval = true,  fetch = FetchType.LAZY)
    @JsonIgnore
    private List<ChiTietGiuong> chiTietGiuongs = new ArrayList<>();

    @OneToMany(mappedBy = "phong", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<SoNguoi> soNguois = new ArrayList<>();

    @OneToMany(mappedBy = "phong", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<GiaPhong> giaPhongs;

    @OneToMany(mappedBy = "phong", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<DuDoanGia> duDoanGias;

    @OneToMany(mappedBy = "phong", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<DatPhong> datPhongs;

    @OneToMany(mappedBy = "phong", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<KhuyenMaiPhong> khuyenMaiPhongs;

    @OneToMany(mappedBy = "phong", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TienIchPhong> tienIchPhongs;


}
