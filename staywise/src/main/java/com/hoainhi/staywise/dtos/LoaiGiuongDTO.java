package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TrangThai;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoaiGiuongDTO {
    private Long id;

    @NotBlank(message = "Tên loại giường không được để trống")
    @Size(max = 100, message = "Tên loại giường không được vượt quá 100 ký tự")
    private String tenGiuong;

    private String hinhAnh;

    private TrangThai trangThai;
}
