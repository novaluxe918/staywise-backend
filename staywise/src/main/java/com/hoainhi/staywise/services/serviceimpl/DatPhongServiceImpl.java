package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.DatPhongDTORequest;
import com.hoainhi.staywise.dtos.DatPhongDTOResponse;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.reponsitories.DanhGiaRepository;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import com.hoainhi.staywise.services.DatPhongService;
import com.hoainhi.staywise.services.PayOSService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class DatPhongServiceImpl implements DatPhongService {
    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private ThanhToanRepository thanhToanRepository;

    @Autowired
    private DanhGiaRepository danhGiaRepository;

    @Autowired
    private PayOSService payOSService;


    private DatPhongDTOResponse mapToResponse(DatPhong dp) {
        String sdtChu = null;
        if (dp.getPhong() != null && dp.getPhong().getHomeStay() != null) {
            HomeStay hs = dp.getPhong().getHomeStay();
            if (hs.getSoDienThoai() != null && !hs.getSoDienThoai().isBlank()) {
                sdtChu = hs.getSoDienThoai();
            } else if (hs.getNguoiDung() != null) {
                sdtChu = hs.getNguoiDung().getSoDienThoai();
            }
        }
        return DatPhongDTOResponse.builder()
                .maDatPhong(dp.getId())
                .maNguoiDung(dp.getNguoiDung().getId())
                .tenNguoiDung(dp.getNguoiDung().getHoTen())
                .sdtChuHomeStay(sdtChu)
                .maPhong(dp.getPhong().getId())
                .tenPhong(dp.getPhong().getTenPhong())
                .tenHomeStay(dp.getPhong().getHomeStay().getTenHomeStay())
                .ngayNhanPhong(dp.getNgayNhanPhong())
                .ngayTraPhong(dp.getNgayTraPhong())
                .ngayDat(dp.getNgayDat())
                .tongTien(dp.getTongTien())
                .ghiChu(dp.getGhiChu())
                .trangThaiDatPhong(dp.getTrangThaiDatPhong())
                .hanThanhToan(dp.getHanThanhToan())
                .hanXacNhan(dp.getHanXacNhan())
                .lyDoHuy(dp.getLyDoHuy())
                .trangThaiThanhToan(layTrangThaiThanhToan(dp))
                .daDanhGia(danhGiaRepository.existsByDatPhong_Id(dp.getId()))
                .build();
    }


    @Override
    @Transactional(readOnly = true)
    public Page<DatPhongDTOResponse> showAll(
            Long maHomeStay,
            TrangThaiDatPhong trangThai,
            String tuKhoa,
            int page,
            int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("ngayDat").descending());
        String keyword = (tuKhoa == null || tuKhoa.trim().isEmpty()) ? null : tuKhoa.trim();

        return datPhongRepository
                .showAllPhanTrang(maHomeStay, trangThai, keyword, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse taoDatPhong(DatPhongDTORequest request) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(request.getMaNguoiDung())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        if (!request.getNgayTraPhong().isAfter(request.getNgayNhanPhong())) {
            throw new IllegalArgumentException("Ngày trả phòng phải sau ngày nhận phòng");
        }

        Phong phong = phongRepository.findByIdForUpdate(request.getMaPhong())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng"));

        boolean daBiDat = datPhongRepository.existsPhongDaBiGiuHoacDat(
                request.getMaPhong(),
                request.getNgayNhanPhong(),
                request.getNgayTraPhong()
        );
        if (daBiDat) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phòng này vừa có người giữ chỗ hoặc đặt trong khoảng ngày bạn chọn. Vui lòng chọn phòng khác!"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        DatPhong datPhong = new DatPhong();
        datPhong.setNguoiDung(nguoiDung);
        datPhong.setPhong(phong);
        datPhong.setNgayNhanPhong(request.getNgayNhanPhong());
        datPhong.setNgayTraPhong(request.getNgayTraPhong());
        datPhong.setNgayDat(now);
        datPhong.setNgayCapNhat(now);
        datPhong.setTongTien(request.getTongTien());
        datPhong.setGhiChu(request.getGhiChu());
        datPhong.setTheLoaiNguoi(request.getTheLoaiNguoi());
        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.CHO_XAC_NHAN);
        datPhong.setHanThanhToan(now.plusMinutes(5));

        if (request.getSoNguoiDats() != null && !request.getSoNguoiDats().isEmpty()) {
            List<SoNguoiDat> danhSachSoNguoi = request.getSoNguoiDats().stream()
                    .filter(item -> item.getSoLuong() > 0)
                    .map(item -> {
                        SoNguoiDat snd = new SoNguoiDat();
                        snd.setDatPhong(datPhong);
                        snd.setTheLoaiNguoi(item.getTheLoaiNguoi());
                        snd.setSoLuong(item.getSoLuong());
                        return snd;
                    })
                    .toList();

            datPhong.setSoNguoiDats(danhSachSoNguoi);
        }

        DatPhong saved = datPhongRepository.save(datPhong);

        ThanhToan thanhToan = new ThanhToan();
        thanhToan.setDatPhong(saved);
        thanhToan.setTrangThaiThanhToan(TrangThaiThanhToan.CHO_THANH_TOAN);
        thanhToan.setSoTien(saved.getTongTien());
        thanhToan.setPhuongThuc("CHUYEN_KHOAN_QR");
        thanhToanRepository.save(thanhToan);

        return DatPhongDTOResponse.builder()
                .maDatPhong(saved.getId())
                .maNguoiDung(saved.getNguoiDung().getId())
                .maPhong(saved.getPhong().getId())
                .ngayNhanPhong(saved.getNgayNhanPhong())
                .ngayTraPhong(saved.getNgayTraPhong())
                .ngayDat(saved.getNgayDat())
                .tongTien(saved.getTongTien())
                .ghiChu(saved.getGhiChu())
                .trangThaiDatPhong(saved.getTrangThaiDatPhong())
                .hanThanhToan(saved.getHanThanhToan())
                .hanXacNhan(saved.getHanXacNhan())
                .lyDoHuy(saved.getLyDoHuy())
                .message("Đặt phòng thành công! Vui lòng thanh toán trong vòng 5 phút để giữ chỗ.")
                .build();
    }

    @Override
    @Transactional
    public void xacNhanThanhToan(Long maDatPhong) {
        LocalDateTime now = LocalDateTime.now();

        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        if (datPhong.getHanThanhToan() != null && now.isAfter(datPhong.getHanThanhToan())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đơn đặt phòng đã hết hạn thanh toán (5 phút)."
            );
        }

        ThanhToan thanhToan = thanhToanRepository.findByDatPhongId(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy thông tin thanh toán"
                ));

        if (thanhToan.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
            return;
        }

        thanhToan.setTrangThaiThanhToan(TrangThaiThanhToan.DA_THANH_TOAN);
        thanhToan.setNgayThanhToan(now);
        thanhToan.setMaGiaoDich("STAYWISE-" + maDatPhong + "-" + System.currentTimeMillis());
        if (thanhToan.getPhuongThuc() == null || thanhToan.getPhuongThuc().isBlank()) {
            thanhToan.setPhuongThuc("CHUYEN_KHOAN_QR");
        }
        thanhToanRepository.save(thanhToan);

        datPhong.setNgayCapNhat(now);
        datPhong.setHanXacNhan(now.plusMinutes(5));
        datPhongRepository.save(datPhong);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse hoanTatDatPhong(Long maDatPhong) {
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        if (datPhong.getTrangThaiDatPhong() != TrangThaiDatPhong.DA_XAC_NHAN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể hoàn tất đơn đang ở trạng thái Đã xác nhận"
            );
        }

        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.HOAN_TAT);
        datPhong.setNgayCapNhat(LocalDateTime.now());

        DatPhong updated = datPhongRepository.save(datPhong);
        return mapToResponse(updated);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse huyDatPhong(Long maDatPhong, String lyDoHuy) {
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        if (datPhong.getTrangThaiDatPhong() == TrangThaiDatPhong.DA_HUY
                || datPhong.getTrangThaiDatPhong() == TrangThaiDatPhong.HOAN_TAT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Không thể hủy đơn ở trạng thái hiện tại"
            );
        }

        LocalDate ngayNhan = datPhong.getNgayNhanPhong().toLocalDate();
        if (!LocalDate.now().isBefore(ngayNhan)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể hủy đơn trước ngày nhận phòng"
            );
        }

        long soNgayConLai = ChronoUnit.DAYS.between(LocalDate.now(), ngayNhan);
        boolean coHoanTien = datPhong.getTrangThaiDatPhong() == TrangThaiDatPhong.CHO_XAC_NHAN
                || soNgayConLai >= 3;

        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.DA_HUY);
        datPhong.setNgayCapNhat(LocalDateTime.now());
        datPhong.setHanThanhToan(null);
        datPhong.setHanXacNhan(null);
        datPhong.setLyDoHuy(
                (lyDoHuy != null && !lyDoHuy.isBlank()) ? lyDoHuy.trim() : "Hủy đơn đặt phòng"
        );

        if (datPhong.getThanhToans() != null && !datPhong.getThanhToans().isEmpty()) {
            java.util.Set<Long> orderCodesToCancel = new java.util.HashSet<>();
            for (ThanhToan tt : datPhong.getThanhToans()) {
                if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN) {
                    tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HUY);
                    if (tt.getMaDonPayOS() != null) {
                        orderCodesToCancel.add(tt.getMaDonPayOS());
                        xoaThongTinLinkPayOS(tt);
                    }
                } else if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN && coHoanTien) {
                    tt.setTrangThaiThanhToan(TrangThaiThanhToan.CHO_HOAN_TIEN);
                }
            }
            thanhToanRepository.saveAll(datPhong.getThanhToans());

            for (Long orderCode : orderCodesToCancel) {
                // Nếu các phòng khác trong cùng nhóm đặt vẫn chưa thanh toán thì reset link cũ
                // để lần thanh toán tiếp theo tạo link mới đúng tổng tiền còn lại.
                List<ThanhToan> siblings = thanhToanRepository.findByMaDonPayOS(orderCode);
                if (!siblings.isEmpty()) {
                    for (ThanhToan sibling : siblings) {
                        if (sibling.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN) {
                            xoaThongTinLinkPayOS(sibling);
                        }
                    }
                    thanhToanRepository.saveAll(siblings);
                }
                payOSService.huyLinkThanhToan(orderCode, datPhong.getLyDoHuy());
            }
        }

        return mapToResponse(datPhongRepository.save(datPhong));
    }

    private void xoaThongTinLinkPayOS(ThanhToan tt) {
        tt.setMaDonPayOS(null);
        tt.setMaLinkThanhToan(null);
        tt.setDuongDanThanhToan(null);
        tt.setMaQr(null);
        tt.setMaNganHang(null);
        tt.setSoTaiKhoan(null);
        tt.setTenChuTaiKhoan(null);
        tt.setNoiDungChuyenKhoan(null);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse xacNhanDaHoanTien(Long maDatPhong) {
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        boolean coDonChoHoan = false;
        if (datPhong.getThanhToans() != null) {
            for (ThanhToan tt : datPhong.getThanhToans()) {
                if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN) {
                    tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HOAN_TIEN);
                    coDonChoHoan = true;
                }
            }
        }

        if (!coDonChoHoan) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đơn này không ở trạng thái chờ hoàn tiền"
            );
        }

        thanhToanRepository.saveAll(datPhong.getThanhToans());
        datPhong.setNgayCapNhat(LocalDateTime.now());
        return mapToResponse(datPhongRepository.save(datPhong));
    }


    @Override
    @Transactional
    public DatPhongDTOResponse xacNhanDatPhong(Long maDatPhong) {
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        if (datPhong.getTrangThaiDatPhong() != TrangThaiDatPhong.CHO_XAC_NHAN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể xác nhận đơn đang ở trạng thái chờ xác nhận"
            );
        }

        ThanhToan thanhToan = thanhToanRepository.findByDatPhongId(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy thông tin thanh toán"
                ));

        if (thanhToan.getTrangThaiThanhToan() != TrangThaiThanhToan.DA_THANH_TOAN) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Chỉ có thể xác nhận đơn đã thanh toán thành công"
            );
        }

        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.DA_XAC_NHAN);
        datPhong.setNgayCapNhat(LocalDateTime.now());
        datPhong.setHanXacNhan(null);

        DatPhong updated = datPhongRepository.save(datPhong);

        return DatPhongDTOResponse.builder()
                .maDatPhong(updated.getId())
                .maNguoiDung(updated.getNguoiDung().getId())
                .maPhong(updated.getPhong().getId())
                .ngayNhanPhong(updated.getNgayNhanPhong())
                .ngayTraPhong(updated.getNgayTraPhong())
                .ngayDat(updated.getNgayDat())
                .tongTien(updated.getTongTien())
                .ghiChu(updated.getGhiChu())
                .trangThaiDatPhong(updated.getTrangThaiDatPhong())
                .hanThanhToan(updated.getHanThanhToan())
                .hanXacNhan(updated.getHanXacNhan())
                .lyDoHuy(updated.getLyDoHuy())
                .message("Đã xác nhận đơn đặt phòng thành công.")
                .build();
    }



    private TrangThaiThanhToan layTrangThaiThanhToan(DatPhong dp) {
        if (dp.getThanhToans() == null || dp.getThanhToans().isEmpty()) {
            return null;
        }
        boolean daThanhToan = dp.getThanhToans().stream()
                .anyMatch(tt -> tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN);
        if (daThanhToan) {
            return TrangThaiThanhToan.DA_THANH_TOAN;
        }
        return dp.getThanhToans().get(dp.getThanhToans().size() - 1).getTrangThaiThanhToan();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatPhongDTOResponse> layDanhSachTheoHomeStay(Long maHomeStay, TrangThaiDatPhong trangThai) {
        List<DatPhong> danhSach = (trangThai != null)
                ? datPhongRepository.findByPhong_HomeStay_IdAndTrangThaiDatPhongOrderByNgayDatDesc(maHomeStay, trangThai)
                : datPhongRepository.findByPhong_HomeStay_IdOrderByNgayDatDesc(maHomeStay);

        return danhSach.stream().map(dp -> DatPhongDTOResponse.builder()
                .maDatPhong(dp.getId())
                .maNguoiDung(dp.getNguoiDung().getId())
                .maPhong(dp.getPhong().getId())
                .ngayNhanPhong(dp.getNgayNhanPhong())
                .ngayTraPhong(dp.getNgayTraPhong())
                .ngayDat(dp.getNgayDat())
                .tongTien(dp.getTongTien())
                .ghiChu(dp.getGhiChu())
                .trangThaiDatPhong(dp.getTrangThaiDatPhong())
                .hanThanhToan(dp.getHanThanhToan())
                .trangThaiThanhToan(layTrangThaiThanhToan(dp))
                .build()
        ).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatPhongDTOResponse> layLichSuDatPhong(Long maNguoiDung, TrangThaiDatPhong trangThai) {
        List<DatPhong> danhSach = (trangThai != null)
                ? datPhongRepository.findByNguoiDung_IdAndTrangThaiDatPhongOrderByNgayDatDesc(maNguoiDung, trangThai)
                : datPhongRepository.findByNguoiDung_IdOrderByNgayDatDesc(maNguoiDung);

        return danhSach.stream()
                .map(this::mapToResponse)
                .toList();
    }



}
