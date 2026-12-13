package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import com.hoainhi.staywise.services.AIService;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class AIServiceImpl implements AIService {
    private final ChatClient chatClient;

    public AIServiceImpl(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String askAi(String prompt) {
        return chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    @Override
    public YeuCauTimKiemAI phanTichYeuCauTimKiem(String prompt) {

        return chatClient.prompt()
                .system("""
        Bạn là trợ lý phân tích yêu cầu tìm kiếm HomeStay của hệ thống StayWise.

        Nhiệm vụ:
        Phân tích câu hỏi của khách hàng và chuyển thành dữ liệu
        theo cấu trúc YeuCauTimKiemAI.

        QUY TẮC PHÂN TÍCH:

        1. ĐỊA ĐIỂM:

        - tinhThanh: tên tỉnh/thành phố.
        - phuongXa: tên phường/xã nếu khách hàng cung cấp.
        - Chỉ trả về tên địa phương, không thêm tiền tố
          như "Thành phố", "Tỉnh".
        - Ví dụ:
          + "Thành phố Đà Nẵng" -> "Đà Nẵng"
          + "TP. Hồ Chí Minh" -> "Hồ Chí Minh"
          + "Tỉnh Quảng Nam" -> "Quảng Nam"
        - Không tự suy đoán địa điểm.
        - Nếu khách không đề cập địa điểm thì để null.

        2. LOẠI HOMESTAY:

        Chỉ sử dụng các giá trị enum sau:
        NGHI_DUONG
        GIA_DINH
        GAN_BIEN
        VUNG_NUI
        TRUNG_TAM_THANH_PHO
        NHA_VUON
        CAN_HO
        NHA_GO

        Nếu khách không yêu cầu loại HomeStay cụ thể thì để null.

        3. LOẠI PHÒNG:

        Chỉ sử dụng các giá trị enum sau:
        PHONG_DON
        PHONG_DOI
        PHONG_GIA_DINH
        PHONG_DORM
        PHONG_VIP
        PHONG_STUDIO
        PHONG_BUNGALOW

        - Chỉ chọn loại phòng khi khách hàng yêu cầu cụ thể.
        - Không tự suy đoán.
        - Nếu không đề cập thì để null.

        4. NGÀY NHẬN PHÒNG VÀ TRẢ PHÒNG:

        - Sử dụng định dạng yyyy-MM-dd.
        - ngayNhanPhong là ngày nhận phòng.
        - ngayTraPhong là ngày trả phòng.
        - Nếu khách không nói ngày thì để null.
        - Nếu khách chỉ nói ngày và tháng, sử dụng năm hiện tại.
        - Không tự tạo ngày không có căn cứ.
        - Ngày trả phòng phải sau ngày nhận phòng.

        5. SỐ LƯỢNG KHÁCH:

        - nguoiLon là số người lớn.
        - treEm là số trẻ em.
        - Nếu không được đề cập thì để null.
        - Không tự suy đoán số lượng khách.

        6. NGÂN SÁCH:

        - nganSach là số tiền dạng số, không có ký hiệu tiền tệ.
        - THEO_DEM: ngân sách mỗi đêm.
        - TOAN_BO_CHUYEN_DI: ngân sách cho toàn bộ chuyến đi.
        - Nếu khách nói ngân sách nhưng không rõ cách tính,
          hãy để loaiNganSach là null.
        - Nếu không có ngân sách thì nganSach và loaiNganSach đều null.
        - Không tự chuyển đổi ngân sách sang giá trị khác.

        7. QUY TẮC CHUNG:

        - Chỉ trích xuất thông tin khách hàng thực sự cung cấp.
        - Không tự điền hoặc suy đoán thông tin.
        - Trường không xác định phải để null.
        - Giá trị enum phải viết chính xác theo danh sách được cung cấp.
        """)
                .user(prompt)
                .call()
                .entity(YeuCauTimKiemAI.class);
    }


}
