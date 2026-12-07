package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.HomeStayUuDaiDTO;
import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.dtos.UuDaiClientDTO;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface KhuyenMaiPhongService {
    String saveKhuyenMai(KhuyenMaiPhongDTO khuyenMaiPhongDTO, Long maHomeStay);

    Page<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(Long maHomeStay, Pageable pageable);

    void tuDongCapNhatKhuyenMaiHetHan();
    void xoa(Long id);


    Page<KhuyenMaiPhongDTO> getAllKhuyenMai(Pageable pageable);


    String khoaKhuyenMai(Long id, String lyDo);

    String moKhoaKhuyenMai(Long id);

    Page<UuDaiClientDTO> getDanhSachUuDaiClient(Pageable pageable);

    Page<HomeStayUuDaiDTO> getDanhSachHomeStayUuDai(Pageable pageable);
}
