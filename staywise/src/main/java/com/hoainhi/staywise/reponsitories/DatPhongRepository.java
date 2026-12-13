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
    @Query("""
        SELECT dp
        FROM DatPhong dp
        WHERE dp.phong.id IN :danhSachMaPhong
          AND dp.ngayNhanPhong < :ngayTraPhong
          AND dp.ngayTraPhong > :ngayNhanPhong
          AND dp.trangThaiDatPhong IN :trangThaiDatPhong
    """)
    List<DatPhong> findDatPhongTrungLich(
            @Param("danhSachMaPhong") List<Long> danhSachMaPhong,
            @Param("ngayNhanPhong") LocalDateTime ngayNhanPhong,
            @Param("ngayTraPhong") LocalDateTime ngayTraPhong,
            @Param("trangThaiDatPhong") List<TrangThaiDatPhong> trangThaiDatPhong
    );
}
