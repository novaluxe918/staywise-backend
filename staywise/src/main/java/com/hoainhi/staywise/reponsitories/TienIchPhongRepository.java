package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.TienIchPhong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TienIchPhongRepository extends JpaRepository<TienIchPhong, Long> {
    List<TienIchPhong> findByPhong_Id(Long phongId);
    void deleteByPhong_Id(Long maPhong);
}
