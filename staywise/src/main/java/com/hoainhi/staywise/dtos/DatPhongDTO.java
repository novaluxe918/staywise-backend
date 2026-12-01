package com.hoainhi.staywise.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DatPhongDTO {

    private List<Long> danhSachMaPhong;
    private LocalDate ngayNhanPhong;

    private LocalDate ngayTraPhong;

    private BigDecimal tongTien;
    private String ghiChu;
    private List<SoNguoiDTO> danhSachSoNguoi;
}
