package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.KhuyenMaiPhong;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    @Modifying
    @Query("""
    UPDATE KhuyenMaiPhong km
    SET km.trangThaiKhuyenMai = :hetHan
    WHERE km.trangThaiKhuyenMai = :dangHoatDong
      AND km.ngayKetThuc <= :thoiDiem
""")
    int capNhatKhuyenMaiHetHan(
            @Param("dangHoatDong") TrangThaiKhuyenMai dangHoatDong,
            @Param("hetHan") TrangThaiKhuyenMai hetHan,
            @Param("thoiDiem") LocalDateTime thoiDiem
    );
}
