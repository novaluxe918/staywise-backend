package com.hoainhi.staywise.services;

import com.hoainhi.staywise.dtos.HomeStayDeXuatAI;

import java.util.List;

public interface AITimKiemService {
    List<HomeStayDeXuatAI> timKiemHomeStay(String prompt);
}

