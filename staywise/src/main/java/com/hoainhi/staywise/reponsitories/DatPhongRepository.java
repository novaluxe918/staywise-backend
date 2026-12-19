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
    List<DatPhong> findByPhong_HomeStay_IdAndTrangThaiDatPhongOrderByNgayDatDesc(
            Long maHomeStay, TrangThaiDatPhong trangThai);

    List<DatPhong> findByPhong_HomeStay_IdOrderByNgayDatDesc(Long maHomeStay);

}
