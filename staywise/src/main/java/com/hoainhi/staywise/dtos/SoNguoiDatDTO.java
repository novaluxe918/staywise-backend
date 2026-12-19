package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TheLoaiNguoi;
import lombok.Data;

@Data
public class SoNguoiDatDTO {
    private TheLoaiNguoi theLoaiNguoi;
    private int soLuong;
}
