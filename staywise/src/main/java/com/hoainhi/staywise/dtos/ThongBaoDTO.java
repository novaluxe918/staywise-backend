package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ThongBaoDTO {
    private Long id;
    private String noiDung;
    private String duongDan;

    private Boolean daDoc;

    private LocalDateTime ngayTao;
}
