package com.hoainhi.staywise.config;

import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.ThanhToan;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class DatPhongScheduler {

    private final DatPhongRepository datPhongRepository;

    private final ThanhToanRepository thanhToanRepository;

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
            dp.setNgayCapNhat(LocalDateTime.now());
            dp.setLyDoHuy("Tự động hủy do chủ nhà quá hạn xác nhận");
            dp.setHanXacNhan(null);

            if (dp.getThanhToans() != null && !dp.getThanhToans().isEmpty()) {
                for (ThanhToan tt : dp.getThanhToans()) {
                    if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
                        tt.setTrangThaiThanhToan(TrangThaiThanhToan.CHO_HOAN_TIEN);
                    }
                }
                thanhToanRepository.saveAll(dp.getThanhToans());
            }
        }

        if (!donQuaHan.isEmpty()) {
            datPhongRepository.saveAll(donQuaHan);
        }
    }


    @Scheduled(fixedRate = 60000)
    @Transactional
    public void hoanTatDonDaTraPhong() {
        List<DatPhong> donCanHoanTat = datPhongRepository.findDonDaQuaNgayTraPhong(
                TrangThaiDatPhong.DA_XAC_NHAN,
                LocalDate.now().atStartOfDay()
        );

        if (donCanHoanTat.isEmpty()) return;

        LocalDateTime now = LocalDateTime.now();
        for (DatPhong dp : donCanHoanTat) {
            dp.setTrangThaiDatPhong(TrangThaiDatPhong.HOAN_TAT);
            dp.setNgayCapNhat(now);
        }

        datPhongRepository.saveAll(donCanHoanTat);
    }

}