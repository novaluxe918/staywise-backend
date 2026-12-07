package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.KhuyenMaiPhong;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface KhuyenMaiPhongRepository extends JpaRepository<KhuyenMaiPhong, Long> {

    List<KhuyenMaiPhong> findByPhong_Id(Long maPhong);
    Page<KhuyenMaiPhong> findAllByPhong_HomeStay_IdAndTrangThaiKhuyenMaiNot(
            Long maHomeStay,
            TrangThaiKhuyenMai trangThai,
            Pageable pageable
    );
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

    @Query("""
    SELECT km
    FROM KhuyenMaiPhong km
    JOIN km.phong p
    JOIN p.homeStay hs
    WHERE km.trangThaiKhuyenMai = :trangThaiKM
      AND km.ngayBatDau <= :thoiDiem
      AND km.ngayKetThuc > :thoiDiem
      AND p.trangThaiPhong = :trangThaiPhong
      AND hs.trangThaiHomeStay = :trangThaiHomeStay
""")
    Page<KhuyenMaiPhong> findUuDaiClient(
            @Param("trangThaiKM") TrangThaiKhuyenMai trangThaiKM,
            @Param("thoiDiem") LocalDateTime thoiDiem,
            @Param("trangThaiPhong") TrangThaiPhong trangThaiPhong,
            @Param("trangThaiHomeStay") TrangThaiHomeStay trangThaiHomeStay,
            Pageable pageable
    );


    @Query("""
    SELECT km
    FROM KhuyenMaiPhong km
    JOIN FETCH km.phong p
    JOIN FETCH p.homeStay hs
    WHERE km.trangThaiKhuyenMai = :trangThaiKM
      AND km.ngayBatDau <= :thoiDiem
      AND km.ngayKetThuc > :thoiDiem
      AND p.trangThaiPhong = :trangThaiPhong
      AND hs.trangThaiHomeStay = :trangThaiHomeStay
""")
    List<KhuyenMaiPhong> findAllUuDaiHomestay(
            @Param("trangThaiKM") TrangThaiKhuyenMai trangThaiKM,
            @Param("thoiDiem") LocalDateTime thoiDiem,
            @Param("trangThaiPhong") TrangThaiPhong trangThaiPhong,
            @Param("trangThaiHomeStay") TrangThaiHomeStay trangThaiHomeStay
    );



    boolean existsByPhong_IdAndIdNotAndTrangThaiKhuyenMaiAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(
            Long maPhong,
            Long id,
            TrangThaiKhuyenMai trangThai,
            LocalDateTime ngayKetThuc,
            LocalDateTime ngayBatDau
    );


    Page<KhuyenMaiPhong> findAllByTrangThaiKhuyenMaiNot(
            TrangThaiKhuyenMai trangThai,
            Pageable pageable
    );


    Page<KhuyenMaiPhong> findAllByTrangThaiKhuyenMai(
            TrangThaiKhuyenMai trangThai,
            Pageable pageable
    );
}
