package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.DanhGia;
import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DanhGiaRepository extends JpaRepository<DanhGia, Long> {
    List<DanhGia> findByHomeStay_IdOrderByNgayDanhGiaDesc(Long maHomeStay);

    // Đếm số đánh giá của HomeStay
    long countByHomeStay_Id(Long maHomeStay);

    // Tính tổng số sao
    List<DanhGia> findByHomeStay_Id(Long maHomeStay);
}
