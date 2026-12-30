package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DoanhThuThangDTO {
    private int thang;
    private BigDecimal doanhThu;
}
