package com.hoainhi.staywise.services;

import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.ThongBao;

import java.util.List;

public interface ThongBaoService {
    void taoThongBao(
            NguoiDung nguoiDung,
            String noiDung,
            String duongDan
    );

    List<ThongBao> layDanhSachThongBao(Long nguoiDungId);

    long demThongBaoChuaDoc(Long nguoiDungId);

    void danhDauDaDoc(Long thongBaoId, Long nguoiDungId);
}
