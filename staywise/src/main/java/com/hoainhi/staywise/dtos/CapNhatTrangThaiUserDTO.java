package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TrangThaiUser;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CapNhatTrangThaiUserDTO {

    @NotNull(message = "Vui lòng chọn trạng thái người dùng")
    private TrangThaiUser trangThaiUser;
}