
package com.hoainhi.staywise.helpers;

import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;
import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiPhong;
import com.hoainhi.staywise.reponsitories.GiaPhongRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class AIHomeStayHelper {

    private final HomeStayRepository homeStayRepository;
    private final GiaPhongRepository giaPhongRepository;

    public List<HomeStayDeXuatAI> timKiemHomeStay(
            YeuCauTimKiemAI yeuCau) {

        List<HomeStay> danhSachHomeStay =
                homeStayRepository.timHomeStayChoAI(
                        TrangThaiHomeStay.DA_DUYET,
                        yeuCau.getTinhThanh(),
                        yeuCau.getPhuongXa(),
                        yeuCau.getTheLoaiHomeStay()
                );

        if (danhSachHomeStay.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> danhSachMaHomeStay = danhSachHomeStay.stream()
                .map(HomeStay::getId)
                .toList();

        List<Object[]> danhSachGia =
                giaPhongRepository.findGiaThapNhatTheoDanhSachHomeStay(
                        danhSachMaHomeStay,
                        TrangThai.DANG_HOAT_DONG,
                        TrangThaiPhong.HOAT_DONG,
                        LocalDate.now()
                );

        Map<Long, BigDecimal> mapGiaThapNhat = new HashMap<>();

        for (Object[] row : danhSachGia) {

            Long maHomeStay = ((Number) row[0]).longValue();

            BigDecimal gia = (BigDecimal) row[1];

            mapGiaThapNhat.put(maHomeStay, gia);
        }

        // 5. Tạo DTO và lọc theo ngân sách nếu có
        return danhSachHomeStay.stream()
                .map(homeStay -> {

                    BigDecimal giaThapNhat =
                            mapGiaThapNhat.get(homeStay.getId());

                    // Có ngân sách thì kiểm tra giá
                    if (yeuCau.getNganSach() != null) {

                        // Không có giá thì không thể xác định phù hợp
                        if (giaThapNhat == null) {
                            return null;
                        }

                        // Chỉ lọc ngân sách theo đêm
                        if (yeuCau.getLoaiNganSach()
                                == com.hoainhi.staywise.enums.LoaiNganSachAI.THEO_DEM
                                && giaThapNhat.compareTo(
                                yeuCau.getNganSach()) > 0) {
                            return null;
                        }
                    }

                    HomeStayDeXuatAI dto = new HomeStayDeXuatAI();

                    dto.setMaHomeStay(homeStay.getId());
                    dto.setTenHomeStay(homeStay.getTenHomeStay());
                    dto.setDiaChi(homeStay.getDiaChi());
                    dto.setTinhThanh(homeStay.getTinhThanh());
                    dto.setPhuongXa(homeStay.getPhuongXa());

                    dto.setTheLoaiHomeStay(
                            homeStay.getTheLoaiHomeStay() == null
                                    ? null
                                    : homeStay.getTheLoaiHomeStay().getLabel()
                    );

                    dto.setGiaThapNhat(giaThapNhat);

                    dto.setDanhSachPhong(Collections.emptyList());
                    dto.setTongTien(null);

                    return dto;

                })
                .filter(dto -> dto != null)
                .toList();
    }
}
