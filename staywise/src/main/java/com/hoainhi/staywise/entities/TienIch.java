package com.hoainhi.staywise.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.hoainhi.staywise.enums.TrangThai;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Entity
@Table(name = "tienich")
public class TienIch {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "matienich")
    private Long id;

    @Column(name = "ten_tien_ich")
    private String tenTienIch;

    @Column(name = "moTa",columnDefinition = "text")
    private String moTa;

    @Column(name = "ngayTao")
    private LocalDateTime ngayTao;

    @Enumerated(EnumType.STRING)
    @Column(name = "trangThai")
    private TrangThai trangThai;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "matheloai", nullable = false)
    private TheLoaiTienIch theLoaiTienIch;

    @OneToMany(mappedBy = "tienIch", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TienIchHomeStay> tienIchHomeStays;

    @OneToMany(mappedBy = "tienIch", fetch = FetchType.LAZY)
    @JsonIgnore
    private List<TienIchPhong> tienIchPhongs;

}
