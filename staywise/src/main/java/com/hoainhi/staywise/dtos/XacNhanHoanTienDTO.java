package com.hoainhi.staywise.dtos;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class XacNhanHoanTienDTO {
    @Size(max = 100, message = "Mã giao dịch hoàn tiền tối đa 100 ký tự")
    private String maGiaoDichHoan;
}
