package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TienIchDTO {
    private Long id;

    @NotBlank(message = "Tên tiện ích không được để trống", groups = ThemMoi.class)
    @Size(max = 60, message = "Tên tiện ích tối đa 60 ký tự")
    private String tenTienIch;

    @Size(max = 500, message = "Mô tả tối đa 500 ký tự")
    private String moTa;

    private LocalDateTime ngayTao;

    @NotNull(message = "Thể loại không được để trống", groups = ThemMoi.class)
    private Long matheloai;

}

