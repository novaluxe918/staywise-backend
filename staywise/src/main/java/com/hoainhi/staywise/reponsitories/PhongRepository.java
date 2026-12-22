package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.dtos.PhongDTO;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PhongRepository extends JpaRepository<Phong, Long> {
    Page<Phong> findByTenPhongContainingIgnoreCase(String tuKhoa, TrangThaiPhong trangThaiPhong, Pageable pageable);
    Page<Phong> findByTrangThaiPhongNot(
            TrangThaiPhong trangThaiPhong,
            Pageable pageable
    );

    Page<Phong> findByHomeStay_IdAndTrangThaiPhongNot(
            Long maHomeStay,
            TrangThaiPhong trangThaiPhong,
            Pageable pageable
    );


    Page<Phong> findByHomeStay_IdAndTenPhongContainingIgnoreCaseAndTrangThaiPhongNot(
            Long maHomeStay,
            String tuKhoa,
            TrangThaiPhong trangThaiPhong,
            Pageable pageable
    );


    @Query(
            value = """
    SELECT p
    FROM Phong p
    WHERE p.trangThaiPhong = :trangThaiHoatDong
      AND p.homeStay.id = :maHomeStay

               AND COALESCE(
                                   (
                                       SELECT SUM(sn.soLuong)
                                       FROM SoNguoi sn
                                       WHERE sn.phong = p
                                         AND sn.theLoaiNguoi = :loaiNguoiLon
                                   ), 0
                               ) >= :nguoiLon

             AND COALESCE(
                                 (
                                     SELECT SUM(sn.soLuong)
                                     FROM SoNguoi sn
                                     WHERE sn.phong = p
                                       AND sn.theLoaiNguoi = :loaiTreEm
                                 ), 0
                             ) >= :treEm

      AND NOT EXISTS (
          SELECT dp.id
          FROM DatPhong dp
          WHERE dp.phong = p
            AND dp.ngayNhanPhong < :ngayTraPhong
            AND dp.ngayTraPhong > :ngayNhanPhong
            AND dp.trangThaiDatPhong IN :trangThaiDatPhong
      )
    """,
            countQuery = """
    SELECT COUNT(p)
    FROM Phong p
    WHERE p.trangThaiPhong = :trangThaiHoatDong
      AND p.homeStay.id = :maHomeStay

      AND COALESCE(
          (
              SELECT SUM(sn.soLuong)
              FROM SoNguoi sn
              WHERE sn.phong = p
                AND sn.theLoaiNguoi = :loaiNguoiLon
          ), 0
      ) >= :nguoiLon

      AND COALESCE(
          (
              SELECT SUM(sn.soLuong)
              FROM SoNguoi sn
              WHERE sn.phong = p
                AND sn.theLoaiNguoi = :loaiTreEm
          ), 0
      ) >= :treEm

      AND NOT EXISTS (
          SELECT dp.id
          FROM DatPhong dp
          WHERE dp.phong = p
            AND dp.ngayNhanPhong < :ngayTraPhong
            AND dp.ngayTraPhong > :ngayNhanPhong
            AND dp.trangThaiDatPhong IN :trangThaiDatPhong
      )
    """
    )
    Page<Phong> timKiemPhongTheoNgay(
            @Param("trangThaiHoatDong") TrangThaiPhong trangThaiHoatDong,
            @Param("maHomeStay") Long maHomeStay,
            @Param("nguoiLon") Integer nguoiLon,
            @Param("treEm") Integer treEm,
            @Param("loaiNguoiLon") TheLoaiNguoi loaiNguoiLon,
            @Param("loaiTreEm") TheLoaiNguoi loaiTreEm,
            @Param("ngayNhanPhong") LocalDateTime ngayNhanPhong,
            @Param("ngayTraPhong") LocalDateTime ngayTraPhong,
            @Param("trangThaiDatPhong") List<TrangThaiDatPhong> trangThaiDatPhong,
            Pageable pageable
    );

    Page<Phong> findDistinctByHomeStay_IdAndTrangThaiPhongNot(Pageable pageable,
            Long maHomeStay,
            TrangThaiPhong trangThaiPhong
    );


    @Query("""
    SELECT DISTINCT p FROM Phong p
    JOIN p.giaPhongs g
    WHERE p.homeStay.id = :maHomeStay
      AND p.trangThaiPhong = :trangThaiPhong
      AND g.trangThai = :trangThaiGia
      AND g.ngayBatDau <= :thoiGianNhanPhong
      AND g.ngayKetThuc >= :thoiGianDemCuoi
      AND EXISTS (
          SELECT s1 FROM SoNguoi s1
          WHERE s1.phong = p
            AND s1.theLoaiNguoi = :loaiNguoiLon
            AND s1.soLuong >= :nguoiLon
      )
      AND (
          :treEm = 0 OR EXISTS (
              SELECT s2 FROM SoNguoi s2
              WHERE s2.phong = p
                AND s2.theLoaiNguoi = :loaiTreEm
                AND s2.soLuong >= :treEm
          )
      )
""")
    Page<Phong> timPhongCoGiaTrongKhoangNgay(
            @Param("maHomeStay") Long maHomeStay,
            @Param("trangThaiPhong") TrangThaiPhong trangThaiPhong,
            @Param("trangThaiGia") TrangThai trangThaiGia,
            @Param("thoiGianNhanPhong") LocalDateTime thoiGianNhanPhong,
            @Param("thoiGianDemCuoi") LocalDateTime thoiGianDemCuoi,
            @Param("nguoiLon") Integer nguoiLon,
            @Param("treEm") Integer treEm,
            @Param("loaiNguoiLon") TheLoaiNguoi loaiNguoiLon,
            @Param("loaiTreEm") TheLoaiNguoi loaiTreEm,
            Pageable pageable
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT p FROM Phong p WHERE p.id = :maPhong")
    Optional<Phong> findByIdForUpdate(@Param("maPhong") Long maPhong);



}
