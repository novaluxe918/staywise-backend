package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DiemDenNoiBatResponse {
    private String tinhThanh;
    private Long soLuong;
    private String anhDaiDien;
}
