package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.DatPhong;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DatPhongRepository extends JpaRepository<DatPhong, Long> {
}
