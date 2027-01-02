package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TaoLinkPayOSRequest {
    private List<Long> maDatPhongs;
    private String returnUrl;
    private String cancelUrl;
}
