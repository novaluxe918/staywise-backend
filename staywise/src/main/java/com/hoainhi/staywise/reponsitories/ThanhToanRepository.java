package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.ThanhToan;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface ThanhToanRepository extends JpaRepository<ThanhToan, Long> {
    @Query("""
    SELECT tt FROM ThanhToan tt
    JOIN FETCH tt.datPhong dp
    JOIN FETCH dp.phong p
    JOIN FETCH p.homeStay hs
    JOIN FETCH dp.nguoiDung nd
    WHERE hs.id = :homeStayId
      AND hs.nguoiDung.id = :ownerId
      AND (:trangThai IS NULL OR tt.trangThaiThanhToan = :trangThai)
    ORDER BY COALESCE(tt.ngayThanhToan, dp.ngayDat) DESC
""")
    List<ThanhToan> findLichSuThanhToanByHomeStay(
            @Param("homeStayId") Long homeStayId,
            @Param("ownerId") Long ownerId,
            @Param("trangThai") TrangThaiThanhToan trangThai
    );

    Optional<ThanhToan> findByDatPhongId(Long maDatPhong);

    List<ThanhToan> findByOrderCode(Long orderCode);


    @Query("SELECT COALESCE(SUM(t.soTien), 0) FROM ThanhToan t " +
            "WHERE t.datPhong.phong.homeStay.id = :homeStayId " +
            "AND t.trangThaiThanhToan = :trangThai " +
            "AND t.ngayThanhToan IS NOT NULL " +
            "AND YEAR(t.ngayThanhToan) = :nam")
    BigDecimal tinhTongTienTheoTrangThai(
            @Param("homeStayId") Long homeStayId,
            @Param("trangThai") TrangThaiThanhToan trangThai,
            @Param("nam") int nam
    );

    @Query("SELECT MONTH(t.ngayThanhToan), COALESCE(SUM(t.soTien), 0) FROM ThanhToan t " +
            "WHERE t.datPhong.phong.homeStay.id = :homeStayId " +
            "AND t.trangThaiThanhToan = :trangThai " +
            "AND t.ngayThanhToan IS NOT NULL " +
            "AND YEAR(t.ngayThanhToan) = :nam " +
            "GROUP BY MONTH(t.ngayThanhToan)")
    List<Object[]> thongKeDoanhThuTheoThang(
            @Param("homeStayId") Long homeStayId,
            @Param("trangThai") TrangThaiThanhToan trangThai,
            @Param("nam") int nam
    );

    @Query("SELECT t.datPhong.phong.id, t.datPhong.phong.tenPhong, COUNT(t), COALESCE(SUM(t.soTien), 0) " +
            "FROM ThanhToan t " +
            "WHERE t.datPhong.phong.homeStay.id = :homeStayId " +
            "AND t.trangThaiThanhToan = :trangThai " +
            "AND t.ngayThanhToan IS NOT NULL " +
            "AND YEAR(t.ngayThanhToan) = :nam " +
            "GROUP BY t.datPhong.phong.id, t.datPhong.phong.tenPhong " +
            "ORDER BY SUM(t.soTien) DESC")
    List<Object[]> topPhongDoanhThu(
            @Param("homeStayId") Long homeStayId,
            @Param("trangThai") TrangThaiThanhToan trangThai,
            @Param("nam") int nam
    );


}
