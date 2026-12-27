package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.DiemDenNoiBatResponse;
import com.hoainhi.staywise.dtos.HomeStayDTO;
import com.hoainhi.staywise.dtos.HomeStayOptionDTO;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.enums.TheLoaiHomeStay;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
public interface HomeStayService {
    Page<HomeStayDTO> showAll(String tuKhoa, int trang, int kichThuoc);
    HomeStay getById(Long id);
    HomeStay duyetHomeStay(Long id);
    HomeStay tuChoiHomeStay(Long id, String lyDoTuChoi);
    void xoa(Long id);
    void ngungKinhDoanh(Long id);
    String saveHomeStay(HomeStayDTO dto, List<MultipartFile> files, Long maChuHomeStay) throws IOException;
    List<HomeStayOptionDTO> layDanhSachHomeStayDaDuyet(String email);
    HomeStayDTO layThongTinHomeStay(Long id);
    List<HomeStayDTO> layHomeStayTheoTheLoai(TheLoaiHomeStay theLoai);
    Page<HomeStayDTO> timKiemHomeStay(
            String tinhThanh,
            TheLoaiHomeStay theLoai,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            Integer soNguoi,
            int trang,
            int kichThuoc
    );
    Page<HomeStayDTO> layDanhSachHomeStayKhamPha(
            int trang,
            int kichThuoc,
            String tinhThanh,
            TheLoaiHomeStay loaiHinh
    );
    List<DiemDenNoiBatResponse> getDiemDenNoiBat(int limit);
}
