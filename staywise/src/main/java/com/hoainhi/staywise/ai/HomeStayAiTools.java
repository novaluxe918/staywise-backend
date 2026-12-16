package com.hoainhi.staywise.ai;

import com.hoainhi.staywise.dtos.HomeStayAiDto;
import com.hoainhi.staywise.entities.GiaPhong;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class HomeStayAiTools {


    private final HomeStayRepository homeStayRepository;

    @Value("${app.frontend-url}")
    private String frontendBaseUrl;

    @Tool(description = "Lấy danh sách toàn bộ HomeStay đang hoạt động kèm địa chỉ, thể loại, mô tả và giá phòng thấp nhất. CHỈ gọi hàm này khi khách hàng có nhu cầu tìm kiếm, hỏi giá, địa điểm hoặc cần tư vấn đặt phòng. KHÔNG gọi khi khách chỉ chào hỏi xã giao.")
    public List<HomeStayAiDto> getAllActiveHomeStays() {
        // Thay TrangThaiHomeStay.DA_DUYET bằng giá trị enum đúng trong project của bạn
        List<HomeStay> homeStays = homeStayRepository.findAllActiveWithRooms(TrangThaiHomeStay.DA_DUYET);

        return homeStays.stream()
                .map(this::mapToAiDto)
                .toList();
    }

    private HomeStayAiDto mapToAiDto(HomeStay hs) {
        // Tính giá phòng thấp nhất của HomeStay (giả sử Phong có hàm getGiaPhong() hoặc getGia())
        Double minPrice = null;
        if (hs.getPhongs() != null && !hs.getPhongs().isEmpty()) {
            minPrice = hs.getPhongs().stream()
                    .filter(p -> p.getGiaPhongs() != null)
                    .flatMap(p -> p.getGiaPhongs().stream())
                    .map(GiaPhong::getGiaPhong)
                    .filter(Objects::nonNull)
                    .map(BigDecimal::doubleValue) // Chuyển từ BigDecimal sang Double
                    .min(Double::compareTo)
                    .orElse(null);
        }

        String fullAddress = String.format("%s, %s, %s", hs.getDiaChi(), hs.getPhuongXa(), hs.getTinhThanh());

        // Cắt ngắn mô tả để tiết kiệm token
        String shortDesc = hs.getMoTa();
        if (shortDesc != null && shortDesc.length() > 150) {
            shortDesc = shortDesc.substring(0, 150) + "...";
        }

        // Tạo link chuẩn theo route Frontend của bạn
        String detailUrl = frontendBaseUrl + "/homestay/" + hs.getId();

        return new HomeStayAiDto(
                hs.getId(),
                hs.getTenHomeStay(),
                hs.getTheLoaiHomeStay() != null ? hs.getTheLoaiHomeStay().name() : "",
                fullAddress,
                minPrice,
                shortDesc,
                detailUrl
        );
    }
}