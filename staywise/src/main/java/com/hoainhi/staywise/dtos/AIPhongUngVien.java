package com.hoainhi.staywise.dtos;


import com.hoainhi.staywise.dtos.ChiTietGiaPhongAI;
import com.hoainhi.staywise.entities.Phong;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Data
public class AIPhongUngVien {

    private Phong phong;

    private int sucChuaNguoiLon;

    private int sucChuaTreEm;

    private BigDecimal tongTien;

    private Map<LocalDate, BigDecimal> giaTheoNgay = new HashMap<>();

    private List<ChiTietGiaPhongAI> chiTietGia = new ArrayList<>();
}
