package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;
import com.hoainhi.staywise.dtos.YeuCauTimKiemAI;
import org.springframework.stereotype.Service;

import java.util.List;


public interface AIService {
    String askAi(String prompt);
    YeuCauTimKiemAI phanTichYeuCauTimKiem(String prompt);
}
