package com.hoainhi.staywise.dtos;

public record HomeStayAiDto(
        Long id,
        String tenHomeStay,
        String theLoai,
        String diaChiDayDu,
        Double giaThapNhat,
        String moTaNgan,
        String url
) {}
