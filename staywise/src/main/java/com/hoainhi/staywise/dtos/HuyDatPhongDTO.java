package com.hoainhi.staywise.dtos;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HuyDatPhongDTO {
    @Size(max = 500, message = "Lý do hủy tối đa 500 ký tự")
    private String lyDoHuy;

    @Size(max = 20, message = "Mã ngân hàng không hợp lệ")
    private String nganHangHoan;

    @Size(max = 50, message = "Số tài khoản tối đa 50 ký tự")
    private String soTaiKhoanHoan;

    @Size(max = 100, message = "Tên chủ tài khoản tối đa 100 ký tự")
    private String tenChuTaiKhoanHoan;
}
