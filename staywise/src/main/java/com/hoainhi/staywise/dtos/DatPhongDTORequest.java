package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TheLoaiNguoi;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class DatPhongDTORequest {
    @NotNull(message = "Thiếu mã người dùng")
    private Long maNguoiDung;

    @NotNull(message = "Thiếu mã phòng")
    private Long maPhong;

    @NotNull(message = "Vui lòng chọn ngày nhận phòng")
    private LocalDateTime ngayNhanPhong;

    @NotNull(message = "Vui lòng chọn ngày trả phòng")
    private LocalDateTime ngayTraPhong;

    @NotNull(message = "Thiếu tổng tiền")
    @DecimalMin(value = "0.01", message = "Tổng tiền phải lớn hơn 0")
    private BigDecimal tongTien;

    @Size(max = 500, message = "Ghi chú tối đa 500 ký tự")
    private String ghiChu;

    private TheLoaiNguoi theLoaiNguoi;

    private List<SoNguoiDatDTO> soNguoiDats = new ArrayList<>();
}
