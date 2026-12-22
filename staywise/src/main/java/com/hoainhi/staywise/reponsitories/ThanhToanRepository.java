package com.hoainhi.staywise.reponsitories;

import com.hoainhi.staywise.entities.ThanhToan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ThanhToanRepository extends JpaRepository<ThanhToan, Long> {
}
