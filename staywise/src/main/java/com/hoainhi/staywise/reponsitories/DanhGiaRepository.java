package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.DanhGia;
import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DanhGiaRepository extends JpaRepository<DanhGia, Long> {
    List<DanhGia> findByHomeStay_IdAndTrangThaiDanhGiaOrderByNgayDanhGiaDesc(
            Long maHomeStay,
            TrangThaiDanhGia trangThaiDanhGia
    );

    List<DanhGia> findByHomeStay_IdAndTrangThaiDanhGia(
            Long maHomeStay,
            TrangThaiDanhGia trangThaiDanhGia
    );

    boolean existsByDatPhong_Id(Long maDatPhong);

    long countByHomeStay_IdAndTrangThaiDanhGia(
            Long maHomeStay,
            TrangThaiDanhGia trangThaiDanhGia
    );

    long countByHomeStay_IdAndTrangThaiDanhGiaAndSoSao(
            Long maHomeStay,
            TrangThaiDanhGia trangThaiDanhGia,
            int soSao
    );

    List<DanhGia> findAllByOrderByNgayDanhGiaDesc();

    List<DanhGia> findByTrangThaiDanhGiaOrderByNgayDanhGiaDesc(
            TrangThaiDanhGia trangThaiDanhGia
    );
}
