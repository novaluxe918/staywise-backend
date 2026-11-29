package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.TienIchPhong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TienIchPhongRepository extends JpaRepository<TienIchPhong, Long> {
    void deleteByPhong_Id(Long maPhong);
}
