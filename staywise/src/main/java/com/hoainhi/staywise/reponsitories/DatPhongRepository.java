package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.ThanhToan;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface DatPhongRepository extends JpaRepository<DatPhong, Long> {
    @Query("""
    SELECT dp FROM DatPhong dp
    WHERE (:ownerId IS NULL OR dp.phong.homeStay.nguoiDung.id = :ownerId)
      AND (:maHomeStay IS NULL OR dp.phong.homeStay.id = :maHomeStay)
      AND (:trangThai IS NULL OR dp.trangThaiDatPhong = :trangThai)
      AND (
          :tuKhoa IS NULL OR :tuKhoa = ''
          OR LOWER(dp.phong.tenPhong) LIKE LOWER(CONCAT('%', :tuKhoa, '%'))
          OR LOWER(dp.nguoiDung.hoTen) LIKE LOWER(CONCAT('%', :tuKhoa, '%'))
          OR CAST(dp.id AS string) LIKE CONCAT('%', :tuKhoa, '%')
      )
    ORDER BY dp.ngayDat DESC
""")
    Page<DatPhong> showAllPhanTrang(
            @Param("ownerId") Long ownerId,
            @Param("maHomeStay") Long maHomeStay,
            @Param("trangThai") TrangThaiDatPhong trangThai,
            @Param("tuKhoa") String tuKhoa,
            Pageable pageable
    );


    List<DatPhong> findByNguoiDung_IdOrderByNgayDatDesc(Long maNguoiDung);

    List<DatPhong> findByNguoiDung_IdAndTrangThaiDatPhongOrderByNgayDatDesc(
            Long maNguoiDung, TrangThaiDatPhong trangThai);

    List<DatPhong> findByPhong_HomeStay_IdAndTrangThaiDatPhongOrderByNgayDatDesc(
            Long maHomeStay, TrangThaiDatPhong trangThai);

    List<DatPhong> findByPhong_HomeStay_IdOrderByNgayDatDesc(Long maHomeStay);

    @Query("""
        SELECT DISTINCT dp.phong.id
        FROM DatPhong dp
        LEFT JOIN dp.thanhToans tt
        WHERE dp.phong.homeStay.id = :maHomeStay
          AND (
              dp.trangThaiDatPhong = com.hoainhi.staywise.enums.TrangThaiDatPhong.DA_XAC_NHAN
              OR (
                  dp.trangThaiDatPhong = com.hoainhi.staywise.enums.TrangThaiDatPhong.CHO_XAC_NHAN
                  AND (
                      tt.trangThaiThanhToan = com.hoainhi.staywise.enums.TrangThaiThanhToan.DA_THANH_TOAN
                      OR dp.hanThanhToan > CURRENT_TIMESTAMP
                  )
              )
          )
          AND dp.ngayNhanPhong < :checkOut
          AND dp.ngayTraPhong > :checkIn
    """)
    List<Long> findMaPhongDaDatTrongKhoangNgay(
            @Param("maHomeStay") Long maHomeStay,
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut
    );

    @Query("""
        SELECT COUNT(DISTINCT dp.id) > 0
        FROM DatPhong dp
        LEFT JOIN dp.thanhToans tt
        WHERE dp.phong.id = :maPhong
          AND (
              dp.trangThaiDatPhong = com.hoainhi.staywise.enums.TrangThaiDatPhong.DA_XAC_NHAN
              OR (
                  dp.trangThaiDatPhong = com.hoainhi.staywise.enums.TrangThaiDatPhong.CHO_XAC_NHAN
                  AND (
                      tt.trangThaiThanhToan = com.hoainhi.staywise.enums.TrangThaiThanhToan.DA_THANH_TOAN
                      OR dp.hanThanhToan > CURRENT_TIMESTAMP
                  )
              )
          )
          AND dp.ngayNhanPhong < :checkOut
          AND dp.ngayTraPhong > :checkIn
    """)
    boolean existsPhongDaBiGiuHoacDat(
            @Param("maPhong") Long maPhong,
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut
    );

    @Query("""
        SELECT DISTINCT dp
        FROM DatPhong dp
        JOIN dp.thanhToans tt
        WHERE dp.trangThaiDatPhong = :ttDatPhong
          AND tt.trangThaiThanhToan = :ttThanhToan
          AND dp.hanThanhToan < :now
    """)
    List<DatPhong> findDonQuaHanThanhToan(
            @Param("ttDatPhong") TrangThaiDatPhong ttDatPhong,
            @Param("ttThanhToan") TrangThaiThanhToan ttThanhToan,
            @Param("now") LocalDateTime now
    );

    @Query("""
    SELECT DISTINCT dp FROM DatPhong dp
    JOIN dp.thanhToans tt
    WHERE dp.trangThaiDatPhong = :trangThaiDatPhong
      AND tt.trangThaiThanhToan = :trangThaiThanhToan
      AND dp.hanXacNhan IS NOT NULL
      AND dp.hanXacNhan < :now
""")
    List<DatPhong> findDonQuaHanXacNhan(
            @Param("trangThaiDatPhong") TrangThaiDatPhong trangThaiDatPhong,
            @Param("trangThaiThanhToan") TrangThaiThanhToan trangThaiThanhToan,
            @Param("now") LocalDateTime now
    );

    @Query("SELECT d.trangThaiDatPhong, COUNT(d) FROM DatPhong d " +
            "WHERE d.phong.homeStay.id = :homeStayId " +
            "AND d.ngayDat IS NOT NULL " +
            "AND YEAR(d.ngayDat) = :nam " +
            "GROUP BY d.trangThaiDatPhong")
    List<Object[]> thongKeTrangThaiDon(
            @Param("homeStayId") Long homeStayId,
            @Param("nam") int nam
    );

    @Query("SELECT d FROM DatPhong d WHERE d.trangThaiDatPhong = :trangThai AND d.ngayTraPhong < :homNay")
    List<DatPhong> findDonDaQuaNgayTraPhong(
            @Param("trangThai") TrangThaiDatPhong trangThai,
            @Param("homNay") LocalDateTime homNay
    );


}
