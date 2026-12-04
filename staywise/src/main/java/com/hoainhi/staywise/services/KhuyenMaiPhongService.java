package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;

import java.util.List;

public interface KhuyenMaiPhongService {
    String saveKhuyenMai(KhuyenMaiPhongDTO khuyenMaiPhongDTO, Long maHomeStay);

    List<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(Long maHomeStay);

    void tuDongCapNhatKhuyenMaiHetHan();
}
