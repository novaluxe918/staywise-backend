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
import com.hoainhi.staywise.response.DanhGiaThongKeResponse;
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
    public DanhGiaResponse phanHoiDanhGia(Long maDanhGia, String phanHoi, String email) {
        NguoiDung chuHomeStay = nguoiDungRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng")
                );

        DanhGia danhGia = danhGiaRepository
                .findById(maDanhGia)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy đánh giá")
                );
        homeStayRepository.findByIdAndNguoiDung_Id(
                danhGia.getHomeStay().getId(),
                chuHomeStay.getId()
        ).orElseThrow(() ->
                new RuntimeException(
                        "Bạn không có quyền phản hồi đánh giá này"
                )
        );

        danhGia.setPhanHoi(phanHoi.trim());
        danhGia.setNgayPhanHoi(LocalDateTime.now());

        DanhGia saved = danhGiaRepository.save(danhGia);

        return DanhGiaHelper.toDTO(saved);
    }

    @Override
    public List<DanhGiaResponse> layDanhSachDanhGia(Long maHomeStay) {
        List<DanhGia> danhSach = danhGiaRepository.findByHomeStay_IdAndTrangThaiDanhGiaOrderByNgayDanhGiaDesc(maHomeStay, TrangThaiDanhGia.HIEN_THI);

        return danhSach.stream().map(DanhGiaHelper::toDTO).toList();
    }

    @Override
    public List<DanhGiaResponse> layDanhGiaTheoHomeStay(Long maHomeStay, String email) {
        NguoiDung chuHomeStay = nguoiDungRepository.findByEmail(email).orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));
        HomeStay homeStay = homeStayRepository
                .findByIdAndNguoiDung_Id(
                        maHomeStay,
                        chuHomeStay.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException(
                                "Bạn không có quyền xem đánh giá HomeStay này"
                        )
                );

        List<DanhGia> danhSach = danhGiaRepository.findByHomeStay_IdAndTrangThaiDanhGiaOrderByNgayDanhGiaDesc(homeStay.getId(), TrangThaiDanhGia.HIEN_THI);

        return danhSach.stream().map(DanhGiaHelper::toDTO)
                .toList();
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


    @Override
    public DanhGiaThongKeResponse thongKeDanhGia(
            Long maHomeStay,
            String email
    ) {
        NguoiDung chuHomeStay = nguoiDungRepository
                .findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng"));

        HomeStay homeStay = homeStayRepository
                .findByIdAndNguoiDung_Id(
                        maHomeStay,
                        chuHomeStay.getId()
                )
                .orElseThrow(() ->
                        new RuntimeException("Bạn không có quyền xem thống kê này"));

        Long id = homeStay.getId();

        long tong = danhGiaRepository.countByHomeStay_Id(id);

        double trungBinh = tinhDiemTrungBinh(id);

        long sao5 = danhGiaRepository.countByHomeStay_IdAndSoSao(id, 5);
        long sao4 = danhGiaRepository.countByHomeStay_IdAndSoSao(id, 4);
        long sao3 = danhGiaRepository.countByHomeStay_IdAndSoSao(id, 3);
        long sao2 = danhGiaRepository.countByHomeStay_IdAndSoSao(id, 2);
        long sao1 = danhGiaRepository.countByHomeStay_IdAndSoSao(id, 1);

        long daPhanHoi =
                danhGiaRepository.countByHomeStay_IdAndPhanHoiIsNotNull(id);

        long chuaPhanHoi = tong - daPhanHoi;

        // 6. Trả kết quả
        return DanhGiaThongKeResponse.builder()
                .tongDanhGia(tong)
                .diemTrungBinh(Math.round(trungBinh * 10.0) / 10.0)
                .soDanhGia5Sao(sao5)
                .soDanhGia4Sao(sao4)
                .soDanhGia3Sao(sao3)
                .soDanhGia2Sao(sao2)
                .soDanhGia1Sao(sao1)
                .daPhanHoi(daPhanHoi)
                .chuaPhanHoi(chuaPhanHoi)
                .build();
    }

    @Override
    public List<DanhGiaResponse> layTatCaDanhGia() {

        List<DanhGia> danhSach =
                danhGiaRepository.findAllByOrderByNgayDanhGiaDesc();

        return danhSach.stream()
                .map(DanhGiaHelper::toDTO)
                .toList();
    }

    @Override
    public DanhGiaResponse anDanhGia(Long maDanhGia) {

        DanhGia danhGia = danhGiaRepository.findById(maDanhGia)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy đánh giá"));

        if (danhGia.getTrangThaiDanhGia() == TrangThaiDanhGia.DA_XOA) {
            throw new RuntimeException("Đánh giá đã bị xóa, không thể ẩn");
        }

        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.AN);

        DanhGia saved = danhGiaRepository.save(danhGia);

        return DanhGiaHelper.toDTO(saved);
    }

    @Override
    public DanhGiaResponse hienThiDanhGia(Long maDanhGia) {

        DanhGia danhGia = danhGiaRepository.findById(maDanhGia)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy đánh giá"));

        if (danhGia.getTrangThaiDanhGia() == TrangThaiDanhGia.DA_XOA) {
            throw new RuntimeException("Đánh giá đã bị xóa, không thể hiển thị lại");
        }

        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.HIEN_THI);

        DanhGia saved = danhGiaRepository.save(danhGia);

        return DanhGiaHelper.toDTO(saved);
    }

}
