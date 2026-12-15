package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.entities.DanhGia;
import com.hoainhi.staywise.response.DanhGiaResponse;
import org.springframework.stereotype.Component;

@Component
public class DanhGiaHelper {

    public static DanhGiaResponse toDTO(DanhGia danhGia) {

        DanhGiaResponse dto = new DanhGiaResponse();

        dto.setId(danhGia.getId());

        dto.setMaNguoiDung(danhGia.getNguoiDung().getId());
        dto.setTenNguoiDung(danhGia.getNguoiDung().getHoTen());
        dto.setAnhDaiDien(
                danhGia.getNguoiDung().getAnhDaiDien()
        );

        dto.setMaHomeStay(danhGia.getHomeStay().getId());

        dto.setSoSao(danhGia.getSoSao());
        dto.setNoiDung(danhGia.getNoiDung());
        dto.setNgayDanhGia(danhGia.getNgayDanhGia());
        dto.setPhanHoi(danhGia.getPhanHoi());
        dto.setNgayPhanHoi(danhGia.getNgayPhanHoi());
        return dto;
    }
}
