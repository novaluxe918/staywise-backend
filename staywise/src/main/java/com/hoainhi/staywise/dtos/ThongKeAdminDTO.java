package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ThongKeAdminDTO {
    private long tongTaiKhoan;
    private long tongNguoiDung;
    private long tongChuNha;
    private long tongAdmin;
    private long homestayHoatDong;
    private long homestayChoDuyet;
    private List<BieuDoThangDTO> tangTruongNguoiDung;
    private List<PhanBoKhuVucDTO> phanBoHomestay;
    private List<HomeStayChoDuyetDTO> danhSachChoDuyet;
}
