package com.hoainhi.staywise.dtos;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class HomeStayUuDaiDTO {

    private Long id;

    private String tenHomeStay;

    private String diaChi;

    private String anhDaiDien;

    private Long maPhong;

    private String tenPhong;

    private BigDecimal giaGocUuDai;

    private String tinhThanh;
    private String phuongXa;
    private BigDecimal giaSauGiamUuDai;

    private BigDecimal phanTramTietKiem;
}

