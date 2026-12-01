package com.hoainhi.staywise.dtos;

import java.time.LocalTime;

public record CauHinhDatPhongDTO(
        LocalTime gioNhanPhong,
        LocalTime gioTraPhong
) {
}
