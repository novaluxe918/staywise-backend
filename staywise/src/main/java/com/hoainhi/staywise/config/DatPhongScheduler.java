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

    @Scheduled(fixedRate = 10000)
    @Transactional
    public void huyDonQuaHanXacNhan() {
        List<DatPhong> donQuaHan = datPhongRepository.findDonQuaHanXacNhan(
                TrangThaiDatPhong.CHO_XAC_NHAN,
                TrangThaiThanhToan.DA_THANH_TOAN,
                LocalDateTime.now()
        );

        for (DatPhong dp : donQuaHan) {
            dp.setTrangThaiDatPhong(TrangThaiDatPhong.DA_HUY);
            dp.setLyDoHuy("Tự động hủy do chủ nhà quá hạn xác nhận");
            dp.setHanXacNhan(null);

            if (dp.getThanhToans() != null) {
                for (ThanhToan tt : dp.getThanhToans()) {
                    if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
                        tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HOAN_TIEN);
                    }
                }
            }
        }

        if (!donQuaHan.isEmpty()) {
            datPhongRepository.saveAll(donQuaHan);
        }
    }

}