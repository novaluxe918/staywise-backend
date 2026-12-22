package com.hoainhi.staywise.config;

import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.ThanhToan;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DatPhongScheduler {

    private final DatPhongRepository datPhongRepository;

    @Scheduled(fixedRate = 60000)
    @Transactional
    public void huyDonQuaHan() {
        List<DatPhong> donQuaHan = datPhongRepository.findDonQuaHanThanhToan(
                TrangThaiDatPhong.CHO_XAC_NHAN,
                TrangThaiThanhToan.CHO_THANH_TOAN,
                LocalDateTime.now()
        );

        for (DatPhong dp : donQuaHan) {
            dp.setTrangThaiDatPhong(TrangThaiDatPhong.DA_HUY);
            if (dp.getThanhToans() != null) {
                for (ThanhToan tt : dp.getThanhToans()) {
                    if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN) {
                        tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HUY);
                    }
                }
            }
        }
        if (!donQuaHan.isEmpty()) {
            datPhongRepository.saveAll(donQuaHan);
        }
    }
}