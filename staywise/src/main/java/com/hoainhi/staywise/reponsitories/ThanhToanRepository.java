package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.ThanhToan;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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

}
