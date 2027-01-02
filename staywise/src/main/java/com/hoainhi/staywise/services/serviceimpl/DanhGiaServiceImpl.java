package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.DanhGiaDTO;
import com.hoainhi.staywise.dtos.DanhGiaResponse;
import com.hoainhi.staywise.dtos.DanhGiaThongKeResponse;
import com.hoainhi.staywise.entities.DanhGia;
import com.hoainhi.staywise.entities.DatPhong;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.TrangThaiDanhGia;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.helpers.DanhGiaHelper;
import com.hoainhi.staywise.reponsitories.DanhGiaRepository;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.DanhGiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class DanhGiaServiceImpl implements DanhGiaService {

    private final DanhGiaRepository danhGiaRepository;
    private final DatPhongRepository datPhongRepository;
    private final HomeStayRepository homeStayRepository;
    private final NguoiDungRepository nguoiDungRepository;

    @Override
    @Transactional
    public DanhGiaResponse themDanhGiaTheoDatPhong(
            Long maDatPhong,
            DanhGiaDTO dto,
            String email
    ) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Không tìm thấy người dùng"
                ));

        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        if (!Objects.equals(datPhong.getNguoiDung().getId(), nguoiDung.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Bạn không có quyền đánh giá đơn đặt phòng này"
            );
        }

        if (datPhong.getTrangThaiDatPhong() != TrangThaiDatPhong.HOAN_TAT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể đánh giá đơn đặt phòng đã hoàn tất"
            );
        }

        if (danhGiaRepository.existsByDatPhong_Id(maDatPhong)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Đơn đặt phòng này đã được đánh giá"
            );
        }

        HomeStay homeStay = datPhong.getPhong().getHomeStay();

        DanhGia danhGia = new DanhGia();
        danhGia.setNguoiDung(nguoiDung);
        danhGia.setHomeStay(homeStay);
        danhGia.setDatPhong(datPhong);
        danhGia.setSoSao(dto.getSoSao());
        danhGia.setNoiDung(dto.getNoiDung().trim());
        danhGia.setNgayDanhGia(LocalDateTime.now());
        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.HIEN_THI);

        DanhGia saved = danhGiaRepository.save(danhGia);
        return DanhGiaHelper.toDTO(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DanhGiaResponse> layDanhSachDanhGia(Long maHomeStay) {
        return danhGiaRepository
                .findByHomeStay_IdAndTrangThaiDanhGiaOrderByNgayDanhGiaDesc(
                        maHomeStay,
                        TrangThaiDanhGia.HIEN_THI
                )
                .stream()
                .map(DanhGiaHelper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DanhGiaResponse> layDanhGiaTheoHomeStay(Long maHomeStay, String email) {
        NguoiDung chuHomeStay = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Không tìm thấy người dùng"
                ));

        HomeStay homeStay = homeStayRepository
                .findByIdAndNguoiDung_Id(maHomeStay, chuHomeStay.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Bạn không có quyền xem đánh giá HomeStay này"
                ));

        return danhGiaRepository
                .findByHomeStay_IdAndTrangThaiDanhGiaOrderByNgayDanhGiaDesc(
                        homeStay.getId(),
                        TrangThaiDanhGia.HIEN_THI
                )
                .stream()
                .map(DanhGiaHelper::toDTO)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Double tinhDiemTrungBinh(Long maHomeStay) {
        List<DanhGia> danhSach = danhGiaRepository.findByHomeStay_IdAndTrangThaiDanhGia(
                maHomeStay,
                TrangThaiDanhGia.HIEN_THI
        );

        if (danhSach.isEmpty()) {
            return 0.0;
        }

        return danhSach.stream()
                .mapToInt(DanhGia::getSoSao)
                .average()
                .orElse(0.0);
    }

    @Override
    @Transactional(readOnly = true)
    public Long demSoDanhGia(Long maHomeStay) {
        return danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGia(
                maHomeStay,
                TrangThaiDanhGia.HIEN_THI
        );
    }

    @Override
    @Transactional(readOnly = true)
    public DanhGiaThongKeResponse thongKeDanhGia(Long maHomeStay, String email) {
        NguoiDung chuHomeStay = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED, "Không tìm thấy người dùng"
                ));

        HomeStay homeStay = homeStayRepository
                .findByIdAndNguoiDung_Id(maHomeStay, chuHomeStay.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN, "Bạn không có quyền xem thống kê này"
                ));

        Long id = homeStay.getId();
        TrangThaiDanhGia tt = TrangThaiDanhGia.HIEN_THI;

        long tong = danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGia(id, tt);
        double trungBinh = tinhDiemTrungBinh(id);

        return DanhGiaThongKeResponse.builder()
                .tongDanhGia(tong)
                .diemTrungBinh(Math.round(trungBinh * 10.0) / 10.0)
                .soDanhGia5Sao(danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGiaAndSoSao(id, tt, 5))
                .soDanhGia4Sao(danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGiaAndSoSao(id, tt, 4))
                .soDanhGia3Sao(danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGiaAndSoSao(id, tt, 3))
                .soDanhGia2Sao(danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGiaAndSoSao(id, tt, 2))
                .soDanhGia1Sao(danhGiaRepository.countByHomeStay_IdAndTrangThaiDanhGiaAndSoSao(id, tt, 1))
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DanhGiaResponse> layTatCaDanhGia(TrangThaiDanhGia trangThai) {
        List<DanhGia> danhSach = (trangThai != null)
                ? danhGiaRepository.findByTrangThaiDanhGiaOrderByNgayDanhGiaDesc(trangThai)
                : danhGiaRepository.findAllByOrderByNgayDanhGiaDesc();

        return danhSach.stream()
                .map(DanhGiaHelper::toDTO)
                .toList();
    }

    @Override
    @Transactional
    public DanhGiaResponse anDanhGia(Long maDanhGia) {
        DanhGia danhGia = danhGiaRepository.findById(maDanhGia)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đánh giá"
                ));

        if (danhGia.getTrangThaiDanhGia() == TrangThaiDanhGia.DA_XOA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đánh giá đã bị xóa, không thể ẩn"
            );
        }

        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.AN);
        return DanhGiaHelper.toDTO(danhGiaRepository.save(danhGia));
    }

    @Override
    @Transactional
    public DanhGiaResponse hienThiDanhGia(Long maDanhGia) {
        DanhGia danhGia = danhGiaRepository.findById(maDanhGia)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đánh giá"
                ));

        if (danhGia.getTrangThaiDanhGia() == TrangThaiDanhGia.DA_XOA) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đánh giá đã bị xóa, không thể hiển thị lại"
            );
        }

        danhGia.setTrangThaiDanhGia(TrangThaiDanhGia.HIEN_THI);
        return DanhGiaHelper.toDTO(danhGiaRepository.save(danhGia));
    }
}
