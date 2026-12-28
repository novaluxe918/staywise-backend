package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.dtos.DiemDenNoiBatResponse;
import com.hoainhi.staywise.dtos.HomeStayOptionDTO;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.enums.TheLoaiHomeStay;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface HomeStayRepository extends JpaRepository<HomeStay, Long> {
   Page<HomeStay> findByTenHomeStayContaining(String tuKhoa, Pageable pageable);
   Page<HomeStay> findByTrangThaiHomeStayNot(TrangThaiHomeStay trangThaiHomeStay, Pageable pageable);

   @Query("""
    SELECT new com.hoainhi.staywise.dtos.HomeStayOptionDTO(
        hs.id,
        hs.tenHomeStay
    )
    FROM HomeStay hs
    WHERE hs.nguoiDung.id = :maChuHomeStay
    AND hs.trangThaiHomeStay = :trangThai
    ORDER BY hs.id DESC
""")
   List<HomeStayOptionDTO> findHomeStayDaDuyet(
           @Param("maChuHomeStay") Long maChuHomeStay,
           @Param("trangThai") TrangThaiHomeStay trangThai
   );

    Optional<HomeStay> findByIdAndNguoiDung_Id(
            Long id,
            Long nguoiDungId
    );

    Page<HomeStay> findByTrangThaiHomeStayAndTheLoaiHomeStay(
            TrangThaiHomeStay trangThai,
            TheLoaiHomeStay theLoai,
            Pageable pageable
    );


    @Query("""
    SELECT hs
    FROM HomeStay hs
    WHERE hs.trangThaiHomeStay = :trangThai
      AND LOWER(TRIM(hs.tinhThanh)) = LOWER(TRIM(:tinhThanh))

      AND (
          :theLoai IS NULL
          OR hs.theLoaiHomeStay = :theLoai
      )

      AND EXISTS (
          SELECT 1
          FROM Phong p
          JOIN p.giaPhongs g
          JOIN p.soNguois s
          WHERE p.homeStay = hs

            AND p.trangThaiPhong = :trangThaiPhong

            AND g.ngayBatDau <= :ngayTraPhong
            AND g.ngayKetThuc >= :ngayNhanPhong
            AND g.trangThai = :trangThaiGia

            AND s.soLuong >= :soNguoi
      )

    ORDER BY hs.id DESC
""")
    Page<HomeStay> timKiemHomeStayTheoTinhThanh(
            @Param("tinhThanh") String tinhThanh,
            @Param("theLoai") TheLoaiHomeStay theLoai,
            @Param("trangThai") TrangThaiHomeStay trangThai,
            @Param("ngayNhanPhong") LocalDateTime ngayNhanPhong,
            @Param("ngayTraPhong") LocalDateTime ngayTraPhong,
            @Param("soNguoi") Integer soNguoi,
            @Param("trangThaiPhong") TrangThaiPhong trangThaiPhong,
            @Param("trangThaiGia") TrangThai trangThaiGia,
            Pageable pageable
    );

    Page<HomeStay> findByTrangThaiHomeStay(
            TrangThaiHomeStay trangThaiHomeStay,
            Pageable pageable
    );

    @Query("""
    SELECT h FROM HomeStay h
    WHERE h.trangThaiHomeStay = :trangThai
      AND (:tinhThanh IS NULL OR :tinhThanh = '' OR h.tinhThanh = :tinhThanh)
      AND (:loaiHinh IS NULL OR h.theLoaiHomeStay = :loaiHinh)
""")
    Page<HomeStay> findKhamPha(
            @Param("trangThai") TrangThaiHomeStay trangThai,
            @Param("tinhThanh") String tinhThanh,
            @Param("loaiHinh") TheLoaiHomeStay loaiHinh,
            Pageable pageable
    );
    long countByTrangThaiHomeStay(TrangThaiHomeStay trangThaiHomeStay);

    List<HomeStay> findTop10ByTrangThaiHomeStayOrderByNgayDangKyDesc(TrangThaiHomeStay trangThaiHomeStay);

    @Query("SELECT h.tinhThanh, COUNT(h) " +
            "FROM HomeStay h " +
            "GROUP BY h.tinhThanh " +
            "ORDER BY COUNT(h) DESC")
    List<Object[]> thongKeHomestayTheoKhuVuc();



    @Query("SELECT DISTINCT h FROM HomeStay h LEFT JOIN FETCH h.phongs WHERE h.trangThaiHomeStay = :trangThai")
    List<HomeStay> findAllActiveWithRooms(@Param("trangThai") TrangThaiHomeStay trangThai);

    @Query("""
    SELECT new com.hoainhi.staywise.dtos.DiemDenNoiBatResponse(
        h.tinhThanh,
        COUNT(DISTINCT h.id),
        MIN(CASE WHEN img.laAnhDaiDien = true THEN img.duongDan ELSE img.duongDan END)
    )
    FROM HomeStay h
    LEFT JOIN h.homeStays img
    WHERE h.trangThaiHomeStay = :trangThai
    GROUP BY h.tinhThanh
    ORDER BY COUNT(DISTINCT h.id) DESC
""")
    List<DiemDenNoiBatResponse> findDiemDenNoiBat(
            @Param("trangThai") TrangThaiHomeStay trangThai,
            Pageable pageable
    );


}
