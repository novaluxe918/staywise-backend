
package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.LoaiGiam;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class UuDaiClientDTO {

    private Long id;
    private String tenKhuyenMai;

    // Thông tin phòng
    private Long maPhong;
    private String tenPhong;

    // Thông tin Homestay
    private Long maHomeStay;
    private String tenHomeStay;
    private String anhDaiDienHomeStay;

    // Thông tin giá
    private BigDecimal giaGoc;
    private BigDecimal giaSauGiam;

    // Thông tin giảm giá
    private LoaiGiam loaiGiam;
    private BigDecimal giaTriGiam;

    // Thời gian áp dụng
    private LocalDateTime ngayBatDau;
    private LocalDateTime ngayKetThuc;
}
