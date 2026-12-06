package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.LoaiGiam;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class KhuyenMaiPhongDTO {

    private Long id;

    @NotNull(message = "Vui lòng chọn phòng")
    private Long maPhong;

    private String tenPhong;

    @NotBlank(message = "Tên chương trình không được để trống")
    private String tenKhuyenMai;

    @NotNull(message = "Vui lòng chọn loại giảm")
    private LoaiGiam loaiGiam;

    @NotNull(message = "Giá trị giảm không được để trống")
    @DecimalMin(value = "0.01", message = "Giá trị giảm phải lớn hơn 0")
    private BigDecimal giaTriGiam;

    @NotNull(message = "Vui lòng chọn ngày bắt đầu")
    private LocalDateTime ngayBatDau;

    @NotNull(message = "Vui lòng chọn ngày kết thúc")
    private LocalDateTime ngayKetThuc;

    private TrangThaiKhuyenMai trangThaiKhuyenMai;


    private String lyDoKiemDuyet;

    private LocalDateTime ngayKiemDuyet;

    private Long maNguoiKiemDuyet;

    private String tenNguoiKiemDuyet;

}
