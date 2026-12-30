package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TopPhongDTO {
    private Long phongId;
    private String tenPhong;
    private long soLuotDat;
    private BigDecimal doanhThu;
}
