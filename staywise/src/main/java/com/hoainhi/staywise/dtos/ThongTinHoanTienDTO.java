package com.hoainhi.staywise.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ThongTinHoanTienDTO {
    @NotBlank(message = "Vui lòng chọn ngân hàng nhận hoàn tiền")
    @Size(max = 20, message = "Mã ngân hàng không hợp lệ")
    private String nganHangHoan;

    @NotBlank(message = "Vui lòng nhập số tài khoản nhận hoàn tiền")
    @Pattern(regexp = "^[0-9A-Za-z]{6,30}$", message = "Số tài khoản không hợp lệ (6-30 ký tự)")
    private String soTaiKhoanHoan;

    @NotBlank(message = "Vui lòng nhập tên chủ tài khoản")
    @Size(max = 100, message = "Tên chủ tài khoản tối đa 100 ký tự")
    private String tenChuTaiKhoanHoan;
}
