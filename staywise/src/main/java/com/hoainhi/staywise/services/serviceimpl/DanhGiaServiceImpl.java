package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.entities.DanhGia;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import com.hoainhi.staywise.helpers.DanhGiaHelper;
import com.hoainhi.staywise.reponsitories.DanhGiaRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.response.DanhGiaResponse;
import com.hoainhi.staywise.services.DanhGiaService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;


@Service
public class DanhGiaServiceImpl implements DanhGiaService {
    @Autowired
    private DanhGiaRepository danhGiaRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Override
    public DanhGiaResponse themDanhGia(Long maHomeStay, DanhGiaDTO dto, String email) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email).orElseThrow(() ->
                new RuntimeException("Không tìm thấy người dùng"));

        HomeStay homeStay = homeStayRepository.findById(maHomeStay)  .orElseThrow(() ->
                new RuntimeException("Không tìm thấy HomeStay"));

        DanhGia danhGia = new DanhGia();

        danhGia.setNguoiDung(nguoiDung);
        danhGia.setHomeStay(homeStay);
        danhGia.setSoSao(dto.getSoSao());
        danhGia.setNoiDung(dto.getNoiDung());
        danhGia.setNgayDanhGia(LocalDateTime.now());


        danhGia.setTrangThaiDanhGia(
                TrangThaiDanhGia.HIEN_THI
        );

        DanhGia saved = danhGiaRepository.save(danhGia);

        return DanhGiaHelper.toDTO(saved);
    }

    @Override
    public List<DanhGiaResponse> layDanhSachDanhGia(Long maHomeStay) {
        List<DanhGia> danhSach = danhGiaRepository.findByHomeStay_IdOrderByNgayDanhGiaDesc(maHomeStay);

        return danhSach.stream().map(DanhGiaHelper::toDTO).toList();
    }

    @Override
    public Double tinhDiemTrungBinh(Long maHomeStay) {
        List<DanhGia> danhSach =
                danhGiaRepository.findByHomeStay_Id(maHomeStay);

        if (danhSach.isEmpty()) {
            return 0.0;
        }

        return danhSach.stream()
                .mapToInt(DanhGia::getSoSao)
                .average()
                .orElse(0.0);
    }

    @Override
    public Long demSoDanhGia(Long maHomeStay) {
        return danhGiaRepository.countByHomeStay_Id(maHomeStay);
    }
}
