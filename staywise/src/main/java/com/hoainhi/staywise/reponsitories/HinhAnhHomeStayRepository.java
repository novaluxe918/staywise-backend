package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.HinhAnhHomeStay;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface HinhAnhHomeStayRepository extends JpaRepository<HinhAnhHomeStay, Long> {
    List<HinhAnhHomeStay> findByHomeStay_Id(Long maHomeStay);
    Optional<HinhAnhHomeStay>
    findFirstByHomeStay_IdAndLaAnhDaiDienTrue(Long maHomeStay);

    List<HinhAnhHomeStay> findByHomeStay_IdInAndLaAnhDaiDienTrue(
            List<Long> danhSachMaHomeStay
    );
}
