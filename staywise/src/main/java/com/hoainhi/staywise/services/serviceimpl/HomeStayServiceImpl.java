package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.DiemDenNoiBatResponse;
import com.hoainhi.staywise.dtos.HomeStayDTO;
import com.hoainhi.staywise.dtos.HomeStayOptionDTO;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.*;
import com.hoainhi.staywise.helpers.HomeStayHelper;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.HomeStayService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class HomeStayServiceImpl implements HomeStayService {

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private HinhAnhHomeStaySeviceImpl hinhAnhHomeStaySevice;

    @Autowired
    private ThongBaoServiceImpl thongBaoService;

    @Autowired
    private HomeStayHelper homeStayHelper;

    @Override
    @Transactional(readOnly = true)
    public Page<HomeStayDTO> showAll(String tuKhoa, int trang, int kichThuoc) {
        Pageable pageable = PageRequest.of(trang, kichThuoc, Sort.by("id").descending());
        Page<HomeStay> homeStays = (tuKhoa == null || tuKhoa.trim().isEmpty())
                ? homeStayRepository.findAll(pageable)
                : homeStayRepository.findByTenHomeStayContaining(tuKhoa.trim(), pageable);

        return homeStayHelper.mapPageHomeStayToDTO(homeStays);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HomeStayDTO> layHomeStayTheoTheLoai(TheLoaiHomeStay theLoai) {
        Pageable pageable = PageRequest.of(0, 4);
        Page<HomeStay> page = homeStayRepository.findByTrangThaiHomeStayAndTheLoaiHomeStay(
                TrangThaiHomeStay.DA_DUYET, theLoai, pageable
        );
        return homeStayHelper.mapListHomeStayToDTO(page.getContent());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HomeStayDTO> timKiemHomeStay(
            String tinhThanh,
            TheLoaiHomeStay theLoai,
            LocalDate ngayNhanPhong,
            LocalDate ngayTraPhong,
            Integer soNguoi,
            int trang,
            int kichThuoc
    ) {
        if (tinhThanh == null || tinhThanh.isBlank()) {
            throw new RuntimeException("Vui lòng chọn tỉnh/thành phố!");
        }

        if (ngayNhanPhong == null || ngayTraPhong == null) {
            throw new RuntimeException("Vui lòng chọn ngày nhận và trả phòng!");
        }

        if (!ngayTraPhong.isAfter(ngayNhanPhong)) {
            throw new RuntimeException("Ngày trả phòng phải sau ngày nhận phòng!");
        }

        if (soNguoi == null || soNguoi <= 0) {
            throw new RuntimeException("Số người phải lớn hơn 0!");
        }

        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        LocalDateTime ngayNhan = ngayNhanPhong.atStartOfDay();

        LocalDateTime ngayTra = ngayTraPhong.minusDays(1)
                .atTime(23, 59, 59);

        Page<HomeStay> homeStays =
                homeStayRepository.timKiemHomeStayTheoTinhThanh(
                        tinhThanh.trim(),
                        theLoai,
                        TrangThaiHomeStay.DA_DUYET,
                        ngayNhan,
                        ngayTra,
                        soNguoi,
                        TrangThaiPhong.HOAT_DONG,
                        TrangThai.DANG_HOAT_DONG,
                        pageable
                );

        return homeStayHelper.mapPageHomeStayToDTO(homeStays);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<HomeStayDTO> layDanhSachHomeStayKhamPha(
            int trang,
            int kichThuoc,
            String tinhThanh,
            TheLoaiHomeStay loaiHinh
    ) {
        Pageable pageable = PageRequest.of(trang, kichThuoc, Sort.by("id").descending());
        Page<HomeStay> homeStays = homeStayRepository.findKhamPha(
                TrangThaiHomeStay.DA_DUYET,
                tinhThanh,
                loaiHinh,
                pageable
        );
        return homeStayHelper.mapPageHomeStayToDTO(homeStays);
    }


    public List<DiemDenNoiBatResponse> getDiemDenNoiBat(int limit) {
        return homeStayRepository.findDiemDenNoiBat(
                TrangThaiHomeStay.DA_DUYET,
                PageRequest.of(0, limit)
        );
    }


    @Override
    @Transactional(readOnly = true)
    public HomeStayDTO layThongTinHomeStay(Long id) {
        HomeStay homeStay = getById(id);
        if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.DA_DUYET) {
            throw new RuntimeException("HomeStay không tồn tại hoặc chưa được công khai!");
        }
        return homeStayHelper.chuyenMotHomeStaySangDTO(homeStay);
    }

    @Override
    public List<HomeStayOptionDTO> layDanhSachHomeStayDaDuyet(String email) {
        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản!"));
        return homeStayRepository.findHomeStayDaDuyet(nguoiDung.getId(), TrangThaiHomeStay.DA_DUYET);
    }

    @Override
    public HomeStay getById(Long id) {
        HomeStay homeStay = homeStayRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy HomeStay!"));
        if (homeStay.getTrangThaiHomeStay() == TrangThaiHomeStay.DA_XOA) {
            throw new RuntimeException("HomeStay đã bị xóa!");
        }
        return homeStay;
    }

    @Override
    @Transactional
    public HomeStay duyetHomeStay(Long id) {

        HomeStay homeStay = getById(id);

        if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.CHO_DUYET) {
            throw new RuntimeException("HomeStay không ở trạng thái chờ duyệt!");
        }

        homeStay.setNgayPheDuyet(LocalDate.now());
        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.DA_DUYET);

        HomeStay saved = homeStayRepository.save(homeStay);

        thongBaoService.taoThongBao(
                homeStay.getNguoiDung(),
                "HomeStay " + homeStay.getTenHomeStay()
                        + " của bạn đã được Admin phê duyệt.",
                "/ho-so"
        );

        return saved;
    }

    @Override
    @Transactional
    public HomeStay tuChoiHomeStay(Long id, String lyDoTuChoi) {

        HomeStay homeStay = getById(id);

        if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.CHO_DUYET) {
            throw new RuntimeException("Chỉ được từ chối HomeStay đang chờ duyệt!");
        }

        if (lyDoTuChoi == null || lyDoTuChoi.trim().isEmpty()) {
            throw new RuntimeException("Lý do từ chối không được để trống!");
        }

        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.TU_CHOI);
        homeStay.setLyDoTuChoi(lyDoTuChoi.trim());

        HomeStay saved = homeStayRepository.save(homeStay);

        thongBaoService.taoThongBao(
                homeStay.getNguoiDung(),
                "HomeStay " + homeStay.getTenHomeStay()
                        + " đã bị từ chối. Lý do: " + lyDoTuChoi.trim(),
                "/ho-so"
        );

        return saved;
    }

    @Override
    @Transactional
    public void xoa(Long id) {

        HomeStay homeStay = getById(id);

        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.DA_XOA);

        homeStayRepository.save(homeStay);

        thongBaoService.taoThongBao(
                homeStay.getNguoiDung(),
                "HomeStay " + homeStay.getTenHomeStay()
                        + " đã bị Admin xóa khỏi hệ thống.",
                "/ho-so"
        );
    }

    @Override
    @Transactional
    public void ngungKinhDoanh(Long id) {

        HomeStay homeStay = getById(id);

        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.TAM_NGUNG);

        homeStayRepository.save(homeStay);

        thongBaoService.taoThongBao(
                homeStay.getNguoiDung(),
                "HomeStay " + homeStay.getTenHomeStay()
                        + " đã bị Admin tạm ngưng kinh doanh.",
                "/ho-so"
        );
    }

    @Override
    @Transactional
    public String saveHomeStay(HomeStayDTO dto, List<MultipartFile> files, Long maChuHomeStay) throws IOException {
        boolean isCreate = (dto.getId() == null);
        NguoiDung chuHomeStay = nguoiDungRepository.findByIdAndVaiTro(maChuHomeStay, VaiTro.OWNER)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chủ HomeStay!"));

        HomeStay homeStay;
        if (isCreate) {
            homeStay = homeStayHelper.taoMoiHomeStay(dto, chuHomeStay);
        } else {
            homeStay = getById(dto.getId());
            homeStayHelper.capNhatThongTinCoBan(homeStay, dto, maChuHomeStay);
        }

        homeStayRepository.save(homeStay);
        homeStayHelper.capNhatTienIch(dto, homeStay, isCreate);
        homeStayHelper.capNhatDichVu(dto, homeStay, isCreate);

        if (files != null && !files.isEmpty()) {
            hinhAnhHomeStaySevice.themAnh(files, homeStay.getId());
        }

        if (isCreate) {

            Page<NguoiDung> danhSachAdmin =
                    nguoiDungRepository.findByVaiTroIn(
                            List.of(VaiTro.ADMIN, VaiTro.SUPER_ADMIN),
                            PageRequest.of(0, 100)
                    );

            for (NguoiDung admin : danhSachAdmin.getContent()) {

                thongBaoService.taoThongBao(
                        admin,
                        "Chủ HomeStay " + chuHomeStay.getHoTen()
                                + " vừa đăng ký HomeStay "
                                + homeStay.getTenHomeStay()
                                + ". Vui lòng kiểm tra và phê duyệt.",
                        "/admin/homestays"
                );
            }
        }

        return isCreate
                ? "Đăng ký HomeStay thành công, đang chờ Admin phê duyệt!"
                : "Cập nhật thông tin HomeStay thành công!";
    }
}