package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class TheLoaiTienTichDTO {

    private Long id;

    @NotBlank(message = "Tên thể loại không được để trống", groups = ThemMoi.class)
    @Size(min = 3, max = 100, message = "Tên thể loại phải từ 3 đến 100 ký tự")
    private String tenTheLoai;

    private String hinhAnh;


}

