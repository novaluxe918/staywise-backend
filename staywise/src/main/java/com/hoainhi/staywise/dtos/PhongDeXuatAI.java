package com.hoainhi.staywise.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class PhongDeXuatAI {
    private Long maPhong;

    private Long maHomeStay;

    private String tenPhong;

    private String loaiPhong;

    private Integer sucChuaNguoiLon;

    private Integer sucChuaTreEm;

    private BigDecimal tongTien;

    private List<ChiTietGiaPhongAI> chiTietGia;
}
