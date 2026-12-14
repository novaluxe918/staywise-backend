package com.hoainhi.staywise.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class HomeStayDeXuatAI {

    private Long maHomeStay;

    private String tenHomeStay;

    private String diaChi;

    private String tinhThanh;

    private String phuongXa;

    private String theLoaiHomeStay;

    private List<PhongDeXuatAI> danhSachPhong;

    private BigDecimal tongTien;

    private BigDecimal giaThapNhat;
}