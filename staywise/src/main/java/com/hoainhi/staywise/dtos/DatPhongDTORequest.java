package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TheLoaiNguoi;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class DatPhongDTORequest {
    private Long maNguoiDung;
    private Long maPhong;
    private LocalDateTime ngayNhanPhong;
    private LocalDateTime ngayTraPhong;
    private BigDecimal tongTien;
    private String ghiChu;
    private TheLoaiNguoi theLoaiNguoi;

    private List<SoNguoiDatDTO> soNguoiDats = new ArrayList<>();
}
