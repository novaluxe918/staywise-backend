package com.hoainhi.staywise.response;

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

    private int soSao;
    private String noiDung;

    private LocalDateTime ngayDanhGia;

    private String phanHoi;
    private LocalDateTime ngayPhanHoi;
}
