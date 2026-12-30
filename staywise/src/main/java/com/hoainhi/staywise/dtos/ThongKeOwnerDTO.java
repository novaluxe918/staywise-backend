package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThongKeOwnerDTO {

    private BigDecimal doanhThuThucNhan;
    private long tongSoDon;
    private BigDecimal tienDaHoan;
    private double tyLeHuy;

    private List<DoanhThuThangDTO> doanhThuTheoThang;
    private List<CoCauDonDTO> coCauTrangThaiDon;
    private List<TopPhongDTO> topPhongDoanhThu;
}
