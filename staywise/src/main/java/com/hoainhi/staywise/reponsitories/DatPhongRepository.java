package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface DatPhongRepository extends JpaRepository<DatPhong, Long> {
    List<DatPhong> findByNguoiDung_IdOrderByNgayDatDesc(Long maNguoiDung);
    List<DatPhong> findByNguoiDung_IdAndTrangThaiDatPhongOrderByNgayDatDesc(
            Long maNguoiDung, TrangThaiDatPhong trangThai);

    List<DatPhong> findByPhong_HomeStay_IdAndTrangThaiDatPhongOrderByNgayDatDesc(
            Long maHomeStay, TrangThaiDatPhong trangThai);

    List<DatPhong> findByPhong_HomeStay_IdOrderByNgayDatDesc(Long maHomeStay);

    @Query("""
    SELECT DISTINCT dp.phong.id
    FROM DatPhong dp
    WHERE dp.phong.homeStay.id = :maHomeStay
      AND dp.trangThaiDatPhong IN (
          com.hoainhi.staywise.enums.TrangThaiDatPhong.CHO_XAC_NHAN,
          com.hoainhi.staywise.enums.TrangThaiDatPhong.DA_XAC_NHAN
      )
      AND dp.ngayNhanPhong < :checkOut
      AND dp.ngayTraPhong > :checkIn
""")
    List<Long> findMaPhongDaDatTrongKhoangNgay(
            @Param("maHomeStay") Long maHomeStay,
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut
    );

}
