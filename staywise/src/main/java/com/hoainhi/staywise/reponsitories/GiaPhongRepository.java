
package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.GiaPhong;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface GiaPhongRepository extends JpaRepository<GiaPhong, Long> {

    // Tìm kiếm giá phòng theo Homestay
    Page<GiaPhong> findByPhong_HomeStay_IdAndPhong_TenPhongContainingIgnoreCaseAndTrangThaiNot(
            Long maHomeStay,
            String tuKhoa,
            TrangThai trangThai,
            Pageable pageable
    );

    // Lấy giá phòng có thời gian hiệu lực giao với khoảng ngày tìm kiếm
    @Query("""
        SELECT gp
        FROM GiaPhong gp
        WHERE gp.phong.id = :maPhong
          AND gp.trangThai = :trangThai
          AND FUNCTION('DATE', gp.ngayBatDau) <= :cuoiNgay
          AND FUNCTION('DATE', gp.ngayKetThuc) >= :dauNgay
        ORDER BY gp.ngayBatDau DESC
    """)
    List<GiaPhong> findGiaPhongTheoNgay(
            @Param("maPhong") Long maPhong,
            @Param("trangThai") TrangThai trangThai,
            @Param("dauNgay") LocalDate dauNgay,
            @Param("cuoiNgay") LocalDate cuoiNgay
    );

    // Lấy danh sách giá phòng của một phòng
    List<GiaPhong> findByPhong_IdOrderByNgayBatDauAsc(Long maPhong);

    @Query("""
    SELECT gp.phong.homeStay.id, MIN(gp.giaPhong)
    FROM GiaPhong gp
    WHERE gp.phong.homeStay.id IN :danhSachMaHomeStay
      AND gp.trangThai = :trangThai
      AND gp.phong.trangThaiPhong = :trangThaiPhong
      AND FUNCTION('DATE', gp.ngayBatDau) <= :ngayHienTai
      AND FUNCTION('DATE', gp.ngayKetThuc) >= :ngayHienTai
    GROUP BY gp.phong.homeStay.id
""")
    List<Object[]> findGiaThapNhatTheoDanhSachHomeStay(
            @Param("danhSachMaHomeStay") List<Long> danhSachMaHomeStay,
            @Param("trangThai") TrangThai trangThai,
            @Param("trangThaiPhong") TrangThaiPhong trangThaiPhong,
            @Param("ngayHienTai") LocalDate ngayHienTai
    );
    // Lấy giá phòng đang có hiệu lực theo ngày
    @Query("""
        SELECT gp
        FROM GiaPhong gp
        WHERE gp.phong.id = :maPhong
          AND gp.trangThai = :trangThai
          AND FUNCTION('DATE', gp.ngayBatDau) <= :ngayHienTai
          AND FUNCTION('DATE', gp.ngayKetThuc) >= :ngayHienTai
        ORDER BY gp.ngayBatDau DESC
    """)
    List<GiaPhong> findGiaPhongHienHanhTheoPhong(
            @Param("maPhong") Long maPhong,
            @Param("trangThai") TrangThai trangThai,
            @Param("ngayHienTai") LocalDate ngayHienTai
    );

    // Lấy giá phòng đang có hiệu lực của nhiều phòng
    @Query("""
        SELECT gp
        FROM GiaPhong gp
        WHERE gp.phong.id IN :danhSachMaPhong
          AND gp.trangThai = :trangThai
          AND FUNCTION('DATE', gp.ngayBatDau) <= :ngayHienTai
          AND FUNCTION('DATE', gp.ngayKetThuc) >= :ngayHienTai
        ORDER BY gp.ngayBatDau DESC
    """)
    List<GiaPhong> findGiaPhongHienHanhTheoDanhSachPhong(
            @Param("danhSachMaPhong") List<Long> danhSachMaPhong,
            @Param("trangThai") TrangThai trangThai,
            @Param("ngayHienTai") LocalDate ngayHienTai
    );


    @Query("""
    SELECT gp
    FROM GiaPhong gp
    WHERE gp.phong.id IN :danhSachMaPhong
      AND gp.trangThai = :trangThai
      AND FUNCTION('DATE', gp.ngayBatDau) <= :cuoiNgay
      AND FUNCTION('DATE', gp.ngayKetThuc) >= :dauNgay
    ORDER BY gp.ngayBatDau DESC
""")
    List<GiaPhong> findGiaPhongTheoDanhSachPhong(
            @Param("danhSachMaPhong") List<Long> danhSachMaPhong,
            @Param("trangThai") TrangThai trangThai,
            @Param("dauNgay") LocalDate dauNgay,
            @Param("cuoiNgay") LocalDate cuoiNgay
    );
}
