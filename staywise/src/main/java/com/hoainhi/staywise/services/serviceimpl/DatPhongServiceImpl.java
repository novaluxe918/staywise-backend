package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.*;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.NguoiHuy;
import com.hoainhi.staywise.enums.TrangThaiDatPhong;
import com.hoainhi.staywise.enums.TrangThaiThanhToan;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.DanhGiaRepository;
import com.hoainhi.staywise.reponsitories.DatPhongRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.reponsitories.ThanhToanRepository;
import com.hoainhi.staywise.services.DatPhongService;
import com.hoainhi.staywise.services.PayOSService;
import com.hoainhi.staywise.services.ThongBaoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class DatPhongServiceImpl implements DatPhongService {
    @Autowired
    private DatPhongRepository datPhongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private ThanhToanRepository thanhToanRepository;

    @Autowired
    private DanhGiaRepository danhGiaRepository;

    @Autowired
    private PayOSService payOSService;

    @Autowired
    private ThongBaoService thongBaoService;

    private ThanhToan layThanhToanChinh(DatPhong dp) {
        if (dp.getThanhToans() == null || dp.getThanhToans().isEmpty()) {
            return null;
        }
        return dp.getThanhToans().stream()
                .filter(tt -> tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN
                        || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_HOAN_TIEN
                        || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN)
                .findFirst()
                .orElse(dp.getThanhToans().get(dp.getThanhToans().size() - 1));
    }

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
        ThanhToan tt = layThanhToanChinh(dp);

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
                .nguoiHuy(dp.getNguoiHuy())
                .trangThaiThanhToan(layTrangThaiThanhToan(dp))
                .phanTramHoan(tt != null ? tt.getPhanTramHoan() : null)
                .soTienHoan(tt != null ? tt.getSoTienHoan() : null)
                .nganHangHoan(tt != null ? tt.getNganHangHoan() : null)
                .soTaiKhoanHoan(tt != null ? tt.getSoTaiKhoanHoan() : null)
                .tenChuTaiKhoanHoan(tt != null ? tt.getTenChuTaiKhoanHoan() : null)
                .maGiaoDichHoan(tt != null ? tt.getMaGiaoDichHoan() : null)
                .ngayHoanTien(tt != null ? tt.getNgayHoanTien() : null)
                .daDanhGia(danhGiaRepository.existsByDatPhong_Id(dp.getId()))
                .build();
    }

    private NguoiDung layNguoiDungHienTai() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập");
        }
        return nguoiDungRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không tìm thấy người dùng"));
    }

    private void kiemTraQuyenQuanLyHomeStay(HomeStay homeStay, NguoiDung currentUser, boolean choPhepAdmin) {
        boolean isOwner = homeStay != null
                && homeStay.getNguoiDung() != null
                && Objects.equals(homeStay.getNguoiDung().getId(), currentUser.getId());
        boolean isAdmin = choPhepAdmin && currentUser.getVaiTro() == VaiTro.ADMIN;
        if (!isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền truy cập hoặc thao tác trên HomeStay này"
            );
        }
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
        NguoiDung currentUser = layNguoiDungHienTai();
        Long ownerId = currentUser.getId();

        if (maHomeStay != null) {
            HomeStay hs = homeStayRepository.findById(maHomeStay)
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy HomeStay"));
            kiemTraQuyenQuanLyHomeStay(hs, currentUser, false);
        }

        Pageable pageable = PageRequest.of(page, size, Sort.by("ngayDat").descending());
        String keyword = (tuKhoa == null || tuKhoa.trim().isEmpty()) ? null : tuKhoa.trim();

        return datPhongRepository
                .showAllPhanTrang(ownerId, maHomeStay, trangThai, keyword, pageable)
                .map(this::mapToResponse);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse taoDatPhong(DatPhongDTORequest request) {
        // Luôn lấy người đặt từ JWT token để tránh giả mạo maNguoiDung
        NguoiDung nguoiDung = layNguoiDungHienTai();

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
        thanhToan.setPhuongThuc("PAYOS_VIETQR");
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
            thanhToan.setPhuongThuc("PAYOS_VIETQR");
        }
        thanhToanRepository.save(thanhToan);

        datPhong.setNgayCapNhat(now);
        datPhong.setHanXacNhan(now.plusMinutes(5));
        datPhongRepository.save(datPhong);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse hoanTatDatPhong(Long maDatPhong) {
        NguoiDung currentUser = layNguoiDungHienTai();
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        kiemTraQuyenQuanLyHomeStay(datPhong.getPhong().getHomeStay(), currentUser, false);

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
    public DatPhongDTOResponse huyDatPhong(Long maDatPhong, HuyDatPhongDTO dto, String userEmail) {
        NguoiDung currentUser = nguoiDungRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        boolean isKhach = Objects.equals(datPhong.getNguoiDung().getId(), currentUser.getId());
        boolean isOwner = datPhong.getPhong() != null
                && datPhong.getPhong().getHomeStay() != null
                && datPhong.getPhong().getHomeStay().getNguoiDung() != null
                && Objects.equals(datPhong.getPhong().getHomeStay().getNguoiDung().getId(), currentUser.getId());
        boolean isAdmin = currentUser.getVaiTro() == VaiTro.ADMIN;

        if (!isKhach && !isOwner && !isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Bạn không có quyền hủy đơn đặt phòng này"
            );
        }

        if (datPhong.getTrangThaiDatPhong() == TrangThaiDatPhong.DA_HUY
                || datPhong.getTrangThaiDatPhong() == TrangThaiDatPhong.HOAN_TAT) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Không thể hủy đơn ở trạng thái hiện tại"
            );
        }

        LocalDateTime ngayNhanPhong = datPhong.getNgayNhanPhong();
        if (!LocalDateTime.now().isBefore(ngayNhanPhong)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đã quá giờ nhận phòng, không thể hủy đơn"
            );
        }

        LocalDate ngayNhan = ngayNhanPhong.toLocalDate();

        NguoiHuy nguoiHuy = isKhach ? NguoiHuy.KHACH : (isOwner ? NguoiHuy.CHU_NHA : NguoiHuy.HE_THONG);
        TrangThaiDatPhong trangThaiTruocKhiHuy = datPhong.getTrangThaiDatPhong();
        long soNgayConLai = ChronoUnit.DAYS.between(LocalDate.now(), ngayNhan);

        int phanTramHoan;
        if (nguoiHuy != NguoiHuy.KHACH) {
            // Chủ homestay hoặc hệ thống hủy -> luôn hoàn 100%
            phanTramHoan = 100;
        } else if (trangThaiTruocKhiHuy == TrangThaiDatPhong.CHO_XAC_NHAN || soNgayConLai >= 7) {
            phanTramHoan = 100;
        } else if (soNgayConLai >= 3) {
            phanTramHoan = 50;
        } else {
            phanTramHoan = 0;
        }

        String lyDo = (dto != null && dto.getLyDoHuy() != null && !dto.getLyDoHuy().isBlank())
                ? dto.getLyDoHuy().trim()
                : (nguoiHuy == NguoiHuy.KHACH ? "Khách hủy đơn đặt phòng" : "Chủ homestay hủy đơn đặt phòng");

        boolean coYeuCauHoanTien = false;
        BigDecimal tongTienHoan = BigDecimal.ZERO;

        if (datPhong.getThanhToans() != null && !datPhong.getThanhToans().isEmpty()) {
            Set<Long> orderCodesToCancel = new HashSet<>();

            // Nếu khách hủy đơn đã thanh toán và thuộc diện được hoàn -> bắt buộc có STK nhận hoàn tiền
            boolean coDonDaThanhToan = datPhong.getThanhToans().stream()
                    .anyMatch(tt -> tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN);

            String nganHang = dto != null && dto.getNganHangHoan() != null ? dto.getNganHangHoan().trim() : null;
            String soTaiKhoan = dto != null && dto.getSoTaiKhoanHoan() != null ? dto.getSoTaiKhoanHoan().trim() : null;
            String tenChuTk = dto != null && dto.getTenChuTaiKhoanHoan() != null ? dto.getTenChuTaiKhoanHoan().trim().toUpperCase() : null;

            if (coDonDaThanhToan && nguoiHuy == NguoiHuy.KHACH && phanTramHoan > 0) {
                if (nganHang == null || nganHang.isBlank()
                        || soTaiKhoan == null || !soTaiKhoan.matches("^[0-9A-Za-z]{6,30}$")
                        || tenChuTk == null || tenChuTk.isBlank()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Vui lòng nhập đầy đủ thông tin ngân hàng, số tài khoản hợp lệ và tên chủ tài khoản để nhận hoàn tiền"
                    );
                }
            }

            for (ThanhToan tt : datPhong.getThanhToans()) {
                if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN) {
                    tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HUY);
                    if (tt.getMaDonPayOS() != null) {
                        orderCodesToCancel.add(tt.getMaDonPayOS());
                        xoaThongTinLinkPayOS(tt);
                    }
                } else if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
                    BigDecimal goc = tt.getSoTien() != null ? tt.getSoTien() : datPhong.getTongTien();
                    BigDecimal soTienHoan = goc
                            .multiply(BigDecimal.valueOf(phanTramHoan))
                            .divide(BigDecimal.valueOf(100), 0, RoundingMode.HALF_UP);

                    tt.setPhanTramHoan(phanTramHoan);
                    tt.setSoTienHoan(soTienHoan);

                    if (phanTramHoan > 0) {
                        tt.setTrangThaiThanhToan(TrangThaiThanhToan.CHO_HOAN_TIEN);
                        if (nganHang != null && !nganHang.isBlank()) {
                            tt.setNganHangHoan(nganHang);
                        }
                        if (soTaiKhoan != null && !soTaiKhoan.isBlank()) {
                            tt.setSoTaiKhoanHoan(soTaiKhoan);
                        }
                        if (tenChuTk != null && !tenChuTk.isBlank()) {
                            tt.setTenChuTaiKhoanHoan(tenChuTk);
                        }
                        coYeuCauHoanTien = true;
                        tongTienHoan = tongTienHoan.add(soTienHoan);
                    }
                }
            }
            thanhToanRepository.saveAll(datPhong.getThanhToans());

            for (Long orderCode : orderCodesToCancel) {
                List<ThanhToan> siblings = thanhToanRepository.findByMaDonPayOS(orderCode);
                if (!siblings.isEmpty()) {
                    for (ThanhToan sibling : siblings) {
                        if (sibling.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_THANH_TOAN) {
                            xoaThongTinLinkPayOS(sibling);
                        }
                    }
                    thanhToanRepository.saveAll(siblings);
                }
                payOSService.huyLinkThanhToan(orderCode, lyDo);
            }
        }

        datPhong.setTrangThaiDatPhong(TrangThaiDatPhong.DA_HUY);
        datPhong.setNgayCapNhat(LocalDateTime.now());
        datPhong.setHanThanhToan(null);
        datPhong.setHanXacNhan(null);
        datPhong.setLyDoHuy(lyDo);
        datPhong.setNguoiHuy(nguoiHuy);

        DatPhong saved = datPhongRepository.save(datPhong);

        // Gửi thông báo
        if (nguoiHuy == NguoiHuy.KHACH) {
            NguoiDung chuNha = saved.getPhong().getHomeStay().getNguoiDung();
            if (chuNha != null) {
                thongBaoService.taoThongBao(
                        chuNha,
                        "Khách hàng đã hủy đơn #" + saved.getId()
                                + " (" + saved.getPhong().getTenPhong() + "). Lý do: " + lyDo,
                        "/quan-ly-dat-phong"
                );
            }
        } else {
            String noiDungKhach = "Đơn #" + saved.getId()
                    + " (" + saved.getPhong().getTenPhong() + ") đã bị hủy. Lý do: " + lyDo;
            if (coYeuCauHoanTien) {
                noiDungKhach += ". Bạn được hoàn 100% (" + dinhDangTien(tongTienHoan)
                        + "). Vui lòng vào Lịch sử đặt phòng để cập nhật STK nhận hoàn tiền.";
            }
            thongBaoService.taoThongBao(saved.getNguoiDung(), noiDungKhach, "/lich-su");
        }

        if (coYeuCauHoanTien) {
            guiThongBaoChoAdmins(
                    "Có yêu cầu hoàn tiền mới cho đơn #" + saved.getId()
                            + " (" + phanTramHoan + "% - " + dinhDangTien(tongTienHoan) + ").",
                    "/admin/hoan-tien"
            );
        }

        return mapToResponse(saved);
    }

    @Override
    @Transactional
    public DatPhongDTOResponse capNhatTaiKhoanHoanTien(
            Long maDatPhong,
            ThongTinHoanTienDTO dto,
            String userEmail
    ) {
        NguoiDung currentUser = nguoiDungRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        if (!Objects.equals(datPhong.getNguoiDung().getId(), currentUser.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Bạn không có quyền cập nhật thông tin hoàn tiền cho đơn này"
            );
        }

        boolean daCapNhat = false;
        if (datPhong.getThanhToans() != null) {
            for (ThanhToan tt : datPhong.getThanhToans()) {
                if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN) {
                    tt.setNganHangHoan(dto.getNganHangHoan().trim());
                    tt.setSoTaiKhoanHoan(dto.getSoTaiKhoanHoan().trim());
                    tt.setTenChuTaiKhoanHoan(dto.getTenChuTaiKhoanHoan().trim().toUpperCase());
                    daCapNhat = true;
                }
            }
        }

        if (!daCapNhat) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Đơn này hiện không ở trạng thái chờ hoàn tiền"
            );
        }

        thanhToanRepository.saveAll(datPhong.getThanhToans());
        datPhong.setNgayCapNhat(LocalDateTime.now());
        DatPhong saved = datPhongRepository.save(datPhong);

        guiThongBaoChoAdmins(
                "Khách hàng đã cập nhật STK nhận hoàn tiền cho đơn #" + saved.getId() + ".",
                "/admin/hoan-tien"
        );

        return mapToResponse(saved);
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
    public DatPhongDTOResponse xacNhanDaHoanTien(
            Long maDatPhong,
            XacNhanHoanTienDTO dto,
            String userEmail
    ) {
        NguoiDung admin = nguoiDungRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));

        if (admin.getVaiTro() != VaiTro.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Chỉ quản trị viên mới có quyền xác nhận hoàn tiền"
            );
        }

        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        boolean coDonChoHoan = false;
        BigDecimal tongHoan = BigDecimal.ZERO;
        LocalDateTime now = LocalDateTime.now();
        String maGdHoan = (dto != null && dto.getMaGiaoDichHoan() != null && !dto.getMaGiaoDichHoan().isBlank())
                ? dto.getMaGiaoDichHoan().trim()
                : null;

        if (datPhong.getThanhToans() != null) {
            for (ThanhToan tt : datPhong.getThanhToans()) {
                if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN) {
                    tt.setTrangThaiThanhToan(TrangThaiThanhToan.DA_HOAN_TIEN);
                    tt.setNgayHoanTien(now);
                    if (maGdHoan != null) {
                        tt.setMaGiaoDichHoan(maGdHoan);
                    }
                    BigDecimal hoan = tt.getSoTienHoan() != null ? tt.getSoTienHoan() : tt.getSoTien();
                    if (hoan != null) {
                        tongHoan = tongHoan.add(hoan);
                    }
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
        datPhong.setNgayCapNhat(now);
        DatPhong saved = datPhongRepository.save(datPhong);

        thongBaoService.taoThongBao(
                saved.getNguoiDung(),
                "Đơn #" + saved.getId() + " đã được StayWise hoàn tiền " + dinhDangTien(tongHoan)
                        + (maGdHoan != null ? " (Mã GD: " + maGdHoan + ")." : "."),
                "/lich-su"
        );

        return mapToResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<YeuCauHoanTienResponse> layDanhSachHoanTienAdmin(TrangThaiThanhToan trangThai) {
        List<ThanhToan> danhSach = thanhToanRepository.findDanhSachHoanTien(trangThai);
        return danhSach.stream().map(tt -> {
            DatPhong dp = tt.getDatPhong();
            Phong phong = dp.getPhong();
            HomeStay hs = phong.getHomeStay();
            NguoiDung khach = dp.getNguoiDung();

            BigDecimal soTienHoan = tt.getSoTienHoan() != null ? tt.getSoTienHoan() : tt.getSoTien();
            String noiDungHoan = "STAYWISE HOAN DON " + dp.getId();
            String qrUrl = payOSService.buildVietQrUrl(
                    tt.getNganHangHoan(),
                    tt.getSoTaiKhoanHoan(),
                    tt.getTenChuTaiKhoanHoan(),
                    soTienHoan,
                    noiDungHoan
            );

            return YeuCauHoanTienResponse.builder()
                    .maThanhToan(tt.getId())
                    .maDatPhong(dp.getId())
                    .maHomeStay(hs.getId())
                    .tenHomeStay(hs.getTenHomeStay())
                    .tenPhong(phong.getTenPhong())
                    .tenKhachHang(khach.getHoTen())
                    .emailKhachHang(khach.getEmail())
                    .sdtKhachHang(khach.getSoDienThoai())
                    .soTienDaThanhToan(tt.getSoTien())
                    .phanTramHoan(tt.getPhanTramHoan() != null ? tt.getPhanTramHoan() : 100)
                    .soTienHoan(soTienHoan)
                    .nguoiHuy(dp.getNguoiHuy())
                    .lyDoHuy(dp.getLyDoHuy())
                    .nganHangHoan(tt.getNganHangHoan())
                    .soTaiKhoanHoan(tt.getSoTaiKhoanHoan())
                    .tenChuTaiKhoanHoan(tt.getTenChuTaiKhoanHoan())
                    .vietQrHoanTienUrl(qrUrl)
                    .maGiaoDichGoc(tt.getMaGiaoDich())
                    .maGiaoDichHoan(tt.getMaGiaoDichHoan())
                    .ngayCapNhatDon(dp.getNgayCapNhat())
                    .ngayHoanTien(tt.getNgayHoanTien())
                    .trangThaiThanhToan(tt.getTrangThaiThanhToan())
                    .build();
        }).toList();
    }

    @Override
    @Transactional
    public DatPhongDTOResponse xacNhanDatPhong(Long maDatPhong) {
        NguoiDung currentUser = layNguoiDungHienTai();
        DatPhong datPhong = datPhongRepository.findById(maDatPhong)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Không tìm thấy đơn đặt phòng"
                ));

        kiemTraQuyenQuanLyHomeStay(datPhong.getPhong().getHomeStay(), currentUser, false);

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
        for (ThanhToan tt : dp.getThanhToans()) {
            if (tt.getTrangThaiThanhToan() == TrangThaiThanhToan.CHO_HOAN_TIEN
                    || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_HOAN_TIEN
                    || tt.getTrangThaiThanhToan() == TrangThaiThanhToan.DA_THANH_TOAN) {
                return tt.getTrangThaiThanhToan();
            }
        }
        return dp.getThanhToans().get(dp.getThanhToans().size() - 1).getTrangThaiThanhToan();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatPhongDTOResponse> layDanhSachTheoHomeStay(Long maHomeStay, TrangThaiDatPhong trangThai) {
        NguoiDung currentUser = layNguoiDungHienTai();
        HomeStay hs = homeStayRepository.findById(maHomeStay)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy HomeStay"));
        kiemTraQuyenQuanLyHomeStay(hs, currentUser, true);

        List<DatPhong> danhSach = (trangThai != null)
                ? datPhongRepository.findByPhong_HomeStay_IdAndTrangThaiDatPhongOrderByNgayDatDesc(maHomeStay, trangThai)
                : datPhongRepository.findByPhong_HomeStay_IdOrderByNgayDatDesc(maHomeStay);

        return danhSach.stream().map(this::mapToResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<DatPhongDTOResponse> layLichSuDatPhong(Long maNguoiDung, TrangThaiDatPhong trangThai) {
        NguoiDung currentUser = layNguoiDungHienTai();
        if (currentUser.getVaiTro() != VaiTro.ADMIN
                && !Objects.equals(currentUser.getId(), maNguoiDung)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền xem lịch sử đặt phòng của người dùng khác"
            );
        }

        List<DatPhong> danhSach = (trangThai != null)
                ? datPhongRepository.findByNguoiDung_IdAndTrangThaiDatPhongOrderByNgayDatDesc(maNguoiDung, trangThai)
                : datPhongRepository.findByNguoiDung_IdOrderByNgayDatDesc(maNguoiDung);

        return danhSach.stream()
                .map(this::mapToResponse)
                .toList();
    }

    private void guiThongBaoChoAdmins(String noiDung, String duongDan) {
        List<NguoiDung> admins = nguoiDungRepository.findByVaiTroIn(
                List.of(VaiTro.ADMIN)
        );
        for (NguoiDung admin : admins) {
            thongBaoService.taoThongBao(admin, noiDung, duongDan);
        }
    }

    private String dinhDangTien(BigDecimal soTien) {
        if (soTien == null) return "0đ";
        return String.format("%,.0fđ", soTien);
    }
}
