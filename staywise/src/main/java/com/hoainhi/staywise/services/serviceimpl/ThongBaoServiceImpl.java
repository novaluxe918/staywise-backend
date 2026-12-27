package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.ThongBaoDTO;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.ThongBao;
import com.hoainhi.staywise.reponsitories.ThongBaoRepository;
import com.hoainhi.staywise.services.ThongBaoService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ThongBaoServiceImpl implements ThongBaoService {

    private final ThongBaoRepository thongBaoRepository;

    @Override
    public void taoThongBao(
            NguoiDung nguoiDung,
            String noiDung,
            String duongDan) {

        ThongBao thongBao = new ThongBao();

        thongBao.setNguoiDung(nguoiDung);
        thongBao.setNoiDung(noiDung);
        thongBao.setDuongDan(duongDan);
        thongBao.setDaDoc(false);
        thongBao.setNgayTao(LocalDateTime.now());

        thongBaoRepository.save(thongBao);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ThongBaoDTO> layDanhSachThongBao(Long nguoiDungId) {

        return thongBaoRepository
                .findByNguoiDung_IdOrderByNgayTaoDesc(nguoiDungId)
                .stream()
                .map(thongBao -> new ThongBaoDTO(
                        thongBao.getId(),
                        thongBao.getNoiDung(),
                        thongBao.getDuongDan(),
                        thongBao.getDaDoc(),
                        thongBao.getNgayTao()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public long demThongBaoChuaDoc(Long nguoiDungId) {
        return thongBaoRepository
                .countByNguoiDung_IdAndDaDocFalse(nguoiDungId);
    }

    @Override
    public void danhDauDaDoc(Long thongBaoId, Long nguoiDungId) {

        ThongBao thongBao = thongBaoRepository
                .findByIdAndNguoiDung_Id(thongBaoId, nguoiDungId)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy thông báo")
                );

        thongBao.setDaDoc(true);

        thongBaoRepository.save(thongBao);
    }
}
