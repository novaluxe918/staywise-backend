package com.hoainhi.staywise.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DatPhongDTO {

    private List<Long> danhSachMaPhong;
    private LocalDateTime ngayNhanPhong;
    private LocalDateTime ngayTraPhong;
    private BigDecimal tongTien;
    private String ghiChu;
    private List<SoNguoiDTO> danhSachSoNguoi; // [{ theLoaiNguoi: "N
}
