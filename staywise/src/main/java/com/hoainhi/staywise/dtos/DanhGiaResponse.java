package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DanhGiaResponse {
    private Long id;

    private Long maNguoiDung;
    private String tenNguoiDung;
    private String anhDaiDien;

    private Long maHomeStay;
    private String tenHomeStay;

    private Long maDatPhong;
    private String tenPhong;

    private int soSao;
    private String noiDung;

    private LocalDateTime ngayDanhGia;

    private TrangThaiDanhGia trangThaiDanhGia;
}
