package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DichVuDTO {
    private Long id;

    @NotBlank(message = "Tên dịch vụ không được để trống", groups = ThemMoi.class)
    @Size(max = 100, message = "Tên dịch vụ không được vượt quá 100 ký tự")
    private String tenDichVu;
}
