package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.KhuyenMaiPhong;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface KhuyenMaiPhongRepository extends JpaRepository<KhuyenMaiPhong, Long> {

    List<KhuyenMaiPhong> findByPhong_Id(Long maPhong);
    List<KhuyenMaiPhong> findByPhong_HomeStay_Id(Long maHomeStay);
    List<KhuyenMaiPhong> findByNguoiTao_Id(Long maNguoiTao);

    List<KhuyenMaiPhong> findByTrangThaiKhuyenMai(
            TrangThaiKhuyenMai trangThai
    );


    boolean existsByPhong_IdAndTrangThaiKhuyenMaiAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(
            Long maPhong,
            TrangThaiKhuyenMai trangThai,
            LocalDateTime ngayKetThuc,
            LocalDateTime ngayBatDau
    );
}
