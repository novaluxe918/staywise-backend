package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.SoNguoiDat;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SoNguoiDatRepository extends JpaRepository<SoNguoiDat, Long> {
}
