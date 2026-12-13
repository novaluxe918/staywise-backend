package com.hoainhi.staywise.dtos;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class ChiTietGiaPhongAI {
    private LocalDate ngay;

    private BigDecimal giaPhong;
}
