package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.DanhGiaResponse;
import com.hoainhi.staywise.entities.DanhGia;
import org.springframework.stereotype.Component;

@Component
public class DanhGiaHelper {

    public static DanhGiaResponse toDTO(DanhGia danhGia) {
        DanhGiaResponse dto = new DanhGiaResponse();

        dto.setId(danhGia.getId());

        if (danhGia.getNguoiDung() != null) {
            dto.setMaNguoiDung(danhGia.getNguoiDung().getId());
            dto.setTenNguoiDung(danhGia.getNguoiDung().getHoTen());
            dto.setAnhDaiDien(danhGia.getNguoiDung().getAnhDaiDien());
        }

        if (danhGia.getHomeStay() != null) {
            dto.setMaHomeStay(danhGia.getHomeStay().getId());
            dto.setTenHomeStay(danhGia.getHomeStay().getTenHomeStay());
        }

        if (danhGia.getDatPhong() != null) {
            dto.setMaDatPhong(danhGia.getDatPhong().getId());
            if (danhGia.getDatPhong().getPhong() != null) {
                dto.setTenPhong(danhGia.getDatPhong().getPhong().getTenPhong());
            }
        }

        dto.setSoSao(danhGia.getSoSao());
        dto.setNoiDung(danhGia.getNoiDung());
        dto.setNgayDanhGia(danhGia.getNgayDanhGia());
        dto.setTrangThaiDanhGia(danhGia.getTrangThaiDanhGia());

        return dto;
    }
}
