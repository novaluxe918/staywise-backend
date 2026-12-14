
package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;
import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import com.hoainhi.staywise.helpers.AIHomeStayHelper;
import com.hoainhi.staywise.helpers.AITimKiemPhongHelper;
import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.AITimKiemService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AITimKiemServiceImpl implements AITimKiemService {

    private final AIService aiService;

    private final AIHomeStayHelper aiHomeStayHelper;

    private final AITimKiemPhongHelper aiTimKiemPhongHelper;

    @Override
    public List<HomeStayDeXuatAI> timKiemHomeStay(String prompt) {
        YeuCauTimKiemAI yeuCau =
                aiService.phanTichYeuCauTimKiem(prompt);

        if (yeuCau == null) {
            throw new IllegalArgumentException(
                    "Không thể phân tích yêu cầu tìm kiếm."
            );
        }


        if ("HOMESTAY".equalsIgnoreCase(yeuCau.getLoaiTimKiem())) {

            return aiHomeStayHelper.timKiemHomeStay(yeuCau);
        }


        if ("PHONG".equalsIgnoreCase(yeuCau.getLoaiTimKiem())) {

            return aiTimKiemPhongHelper.timKiemPhong(yeuCau);
        }


        throw new IllegalArgumentException(
                "Loại tìm kiếm không hợp lệ."
        );
    }
}
