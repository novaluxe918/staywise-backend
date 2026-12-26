package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.ThongBao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ThongBaoRepository extends JpaRepository<ThongBao, Long> {
    List<ThongBao> findByNguoiDung_IdOrderByNgayTaoDesc(Long nguoiDungId);

    long countByNguoiDung_IdAndDaDocFalse(Long nguoiDungId);

    Optional<ThongBao> findByIdAndNguoiDung_Id(
            Long id,
            Long nguoiDungId
    );
}
