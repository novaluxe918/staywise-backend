package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class HomeStayChoDuyetDTO {
    private Long id;
    private String tenHomeStay;
    private String tenChuNha;
    private String tinhThanh;
    private String phuongXa;
    private LocalDate ngayDangKy;
}
