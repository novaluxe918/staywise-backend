package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.LoaiNganSachAI;
import com.hoainhi.staywise.enums.LoaiPhong;
import com.hoainhi.staywise.enums.TheLoaiHomeStay;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class YeuCauTimKiemAI {
    private String tinhThanh;

    private String phuongXa;

    private TheLoaiHomeStay theLoaiHomeStay;

    private String loaiPhong;

    private LocalDate ngayNhanPhong;

    private LocalDate ngayTraPhong;

    private Integer nguoiLon;

    private Integer treEm;

    private BigDecimal nganSach;

    private LoaiNganSachAI loaiNganSach;

    private String loaiTimKiem;
}
