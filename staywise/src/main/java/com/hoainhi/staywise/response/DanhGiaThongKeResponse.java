
package com.hoainhi.staywise.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DanhGiaThongKeResponse {

    private long tongDanhGia;

    private double diemTrungBinh;

    private long soDanhGia5Sao;
    private long soDanhGia4Sao;
    private long soDanhGia3Sao;
    private long soDanhGia2Sao;
    private long soDanhGia1Sao;

    private long daPhanHoi;
    private long chuaPhanHoi;
}
