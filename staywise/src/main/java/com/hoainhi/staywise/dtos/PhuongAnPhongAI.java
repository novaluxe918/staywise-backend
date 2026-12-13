package com.hoainhi.staywise.dtos;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

@Data
public class PhuongAnPhongAI {

    private List<PhongDeXuatAI> danhSachPhong;

    private Integer tongNguoiLon;

    private Integer tongTreEm;

    private BigDecimal tongTien;
}