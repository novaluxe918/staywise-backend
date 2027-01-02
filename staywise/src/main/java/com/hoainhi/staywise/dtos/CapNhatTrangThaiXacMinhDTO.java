package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TrangThaiXacMinh;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CapNhatTrangThaiXacMinhDTO {
    @NotNull(message = "Vui lòng chọn trạng thái xác minh")
    private TrangThaiXacMinh trangThaiXacMinh;

    @Size(max = 500, message = "Lý do từ chối tối đa 500 ký tự")
    private String lyDoTuChoiXacMinh;
}
