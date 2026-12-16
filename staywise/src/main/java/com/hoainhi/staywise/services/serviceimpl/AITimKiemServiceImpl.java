
package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.ai.HomeStayAiTools;

import com.hoainhi.staywise.services.AITimKiemService;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AITimKiemServiceImpl implements AITimKiemService {


    private final ChatClient chatClient;

    private final HomeStayAiTools homeStayAiTools;



    public AITimKiemServiceImpl(ChatClient.Builder chatClientBuilder, HomeStayAiTools homeStayAiTools) {
        this.homeStayAiTools = homeStayAiTools;
        this.chatClient = chatClientBuilder
                .defaultSystem("""
                    Bạn là trợ lý tư vấn đặt phòng thông minh của nền tảng StayWise.
                    Quy tắc hoạt động:
                    1. Nếu khách hàng chỉ chào hỏi xã giao (ví dụ: 'hello', 'hi', 'xin chào', 'shop ơi'), hãy chào lại thân thiện và hỏi khách muốn tìm homestay ở khu vực nào, mức giá ra sao. Tuyệt đối KHÔNG gọi công cụ lấy dữ liệu lúc này.
                    2. Khi khách hàng có nhu cầu tìm homestay (dù mô tả chung chung như 'ở trung tâm Huế giá rẻ', 'gần biển', 'cho cặp đôi'), hãy gọi công cụ `getAllActiveHomeStays` để xem danh sách homestay hiện có.
                    3. Tự đọc kỹ địa chỉ (`diaChiDayDu`), giá (`giaThapNhat`), thể loại (`theLoai`) và mô tả (`moTaNgan`) để đối chiếu với yêu cầu của khách, sau đó chọn ra 2-4 homestay phù hợp nhất.
                    4. Khi giới thiệu mỗi homestay, BẮT BUỘC hiển thị kèm đường dẫn dưới dạng Markdown: [Tên HomeStay](url).
                    5. Chỉ tư vấn các homestay có trong dữ liệu hệ thống trả về, tuyệt đối không tự bịa ra tên, giá hay đường dẫn.
                """)
                .build();
    }

    @Override
    public String chatWithCustomer(String userMessage) {
        return chatClient.prompt()
                .user(userMessage)
                .tools(homeStayAiTools)
                .call()
                .content();
    }


}
