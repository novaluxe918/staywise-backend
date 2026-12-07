package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.HinhAnhHomeStayDTO;
import com.hoainhi.staywise.dtos.HomeStayDTO;
import com.hoainhi.staywise.dtos.HomeStayOptionDTO;
import com.hoainhi.staywise.entities.*;
import com.hoainhi.staywise.enums.TheLoaiHomeStay;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.*;
import com.hoainhi.staywise.services.HomeStayService;
import com.hoainhi.staywise.services.cloudinary.CloudinaryService;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class HomeStayServiceImpl implements HomeStayService {

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private TienIchRepository tienIchRepository;

    @Autowired
    private DichVuRepository dichVuRepository;
    @Autowired
    private TienIchHomeServiceImpl tienIchHomeService;

    @Autowired
    private HomeStayDichVuImpl homeStayDichVu;

    @Autowired
    private HinhAnhHomeStaySeviceImpl hinhAnhHomeStaySevice;

    @Autowired
    private Validator validator;

    @Autowired
    private TienIchHomeStayRepository tienIchHomeStayRepository;

    @Autowired
    private HomeStayDichVuRepository homeStayDichVuRepository;

    @Autowired
    private GiaPhongRepository giaPhongRepository;

    @Autowired
    private CloudinaryService cloudinaryService;



    @Override
    public Page<HomeStayDTO> showAll(
            String tuKhoa,
            int trang,
            int kichThuoc
    ) {
        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        Page<HomeStay> homeStays;

        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {
            homeStays = homeStayRepository.findAll(pageable);
        } else {
            homeStays = homeStayRepository.findByTenHomeStayContaining(
                    tuKhoa.trim(),
                    pageable
            );
        }

        // 1. Lấy danh sách mã HomeStay trong trang hiện tại
        List<Long> danhSachMaHomeStay = homeStays.getContent()
                .stream()
                .map(HomeStay::getId)
                .toList();

        // 2. Truy vấn giá thấp nhất của từng HomeStay
        Map<Long, BigDecimal> mapGiaThapNhat = new HashMap<>();

        if (!danhSachMaHomeStay.isEmpty()) {

            List<Object[]> ketQuaGia =
                    giaPhongRepository.findGiaThapNhatTheoDanhSachHomeStay(
                            danhSachMaHomeStay,
                            TrangThai.DANG_HOAT_DONG,
                            LocalDate.now()
                    );

            mapGiaThapNhat = ketQuaGia.stream()
                    .collect(Collectors.toMap(
                            row -> (Long) row[0],
                            row -> (BigDecimal) row[1]
                    ));
        }

        Map<Long, BigDecimal> finalMapGiaThapNhat = mapGiaThapNhat;

        return homeStays.map(homeStay ->
                chuyenHomeStaySangDTO(
                        homeStay,
                        finalMapGiaThapNhat.get(homeStay.getId())
                )
        );
    }


    @Override
    public HomeStay getById(Long id) {
        HomeStay homeStay = homeStayRepository.findById(id).orElseThrow(() -> new RuntimeException("Khong tim thay homestay"));
        if(homeStay.getTrangThaiHomeStay() == TrangThaiHomeStay.DA_XOA){
            throw new RuntimeException("Homestay da bi xoa");
        }
        return homeStay;
    }

    @Override
    public HomeStay duyetHomeStay(Long id) {
        HomeStay homeStay = homeStayRepository.findById(id).orElseThrow(() -> new RuntimeException("Khong tim thay homestay"));
        if(homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.CHO_DUYET){
             throw new RuntimeException("HomeStay khong o trang thai cho duyet");

        }
        homeStay.setNgayPheDuyet(LocalDate.now());
        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.DA_DUYET);
        return homeStayRepository.save(homeStay);
    }

    @Override
    @Transactional
    public HomeStay tuChoiHomeStay(Long id, String lyDoTuChoi) {

        HomeStay homeStay = homeStayRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy HomeStay")
                );

        if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.CHO_DUYET) {
            throw new RuntimeException(
                    "Chỉ được từ chối HomeStay đang chờ duyệt!"
            );
        }

        if (lyDoTuChoi == null || lyDoTuChoi.trim().isEmpty()) {
            throw new RuntimeException("Lý do từ chối không được để trống");
        }

        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.TU_CHOI);
        homeStay.setLyDoTuChoi(lyDoTuChoi.trim());

        return homeStayRepository.save(homeStay);
    }

    @Override
    public void xoa(Long id) {
        HomeStay homeStay = homeStayRepository.findById(id).orElseThrow(() -> new RuntimeException("Khong tim thay HomeStay"));
        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.DA_XOA);
        homeStayRepository.save(homeStay);
    }

    @Override
    public void ngungKinhDoanh(Long id) {
        HomeStay homeStay = homeStayRepository
                .findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy HomeStay")
                );

        homeStay.setTrangThaiHomeStay(
                TrangThaiHomeStay.TAM_NGUNG
        );

        homeStayRepository.save(homeStay);
    }


    @Override
    @Transactional
    public String saveHomeStay(HomeStayDTO dto, List<MultipartFile> files, Long maChuHomeStay) throws IOException {
        boolean isCreate = (dto.getId() == null);
        NguoiDung chuHomeStay = nguoiDungRepository.findByIdAndVaiTro(maChuHomeStay, VaiTro.OWNER)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy chủ HomeStay"));

        HomeStay homeStay = isCreate
                ? createNewHomeStay(dto, chuHomeStay)
                : updateExistingHomeStay(dto, maChuHomeStay);

        homeStayRepository.save(homeStay);


        updateTienIch(dto, homeStay);
        updateDichVu(dto, homeStay);


        if (files != null && !files.isEmpty()) {
            hinhAnhHomeStaySevice.themAnh(files, homeStay.getId());
        }

        return isCreate
                ? "Đăng ký HomeStay thành công, đang chờ Admin phê duyệt!"
                : "Cập nhật thông tin HomeStay thành công!";
    }


    private HomeStay createNewHomeStay(HomeStayDTO dto, NguoiDung chuHomeStay) {
        Set<ConstraintViolation<HomeStayDTO>> violations = validator.validate(dto);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        HomeStay homeStay = new HomeStay();
        BeanUtils.copyProperties(dto, homeStay);
        homeStay.setNguoiDung(chuHomeStay);
        homeStay.setTrangThaiHomeStay(TrangThaiHomeStay.CHO_DUYET);
        homeStay.setNgayDangKy(LocalDate.now());
        return homeStay;
    }

    private HomeStay updateExistingHomeStay(HomeStayDTO dto, Long maChuHomeStay) {
        HomeStay homeStay = homeStayRepository.findById(dto.getId())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy HomeStay!"));

        if (!homeStay.getNguoiDung().getId().equals(maChuHomeStay)) {
            throw new RuntimeException("Bạn không có quyền cập nhật HomeStay này!");
        }

        Optional.ofNullable(dto.getTenHomeStay()).ifPresent(homeStay::setTenHomeStay);
        Optional.ofNullable(dto.getMoTa()).ifPresent(homeStay::setMoTa);
        Optional.ofNullable(dto.getPhuongXa()).ifPresent(homeStay::setPhuongXa);
        Optional.ofNullable(dto.getTinhThanh()).ifPresent(homeStay::setTinhThanh);
        Optional.ofNullable(dto.getEmail()).ifPresent(homeStay::setEmail);
        Optional.ofNullable(dto.getDiaChi()).ifPresent(homeStay::setDiaChi);
        Optional.ofNullable(dto.getSoDienThoai()).ifPresent(homeStay::setSoDienThoai);

        return homeStay;
    }

    private void updateTienIch(HomeStayDTO dto, HomeStay homeStay) {
        if (!Boolean.TRUE.equals(dto.getCapNhatTienIchHS())) return;

        tienIchHomeStayRepository.deleteByHomeStay_Id(homeStay.getId());
        List<Long> ids = dto.getDanhSachTienIchHS();
        if (ids == null || ids.isEmpty()) return;

        List<TienIch> tienIchList = tienIchRepository.findAllById(ids);
        if (tienIchList.size() != ids.size()) {
            throw new RuntimeException("Một hoặc nhiều tiện ích không tồn tại!");
        }

        List<TienIchHomeStay> entities = tienIchList.stream().map(ti -> {
            TienIchHomeStay entity = new TienIchHomeStay();
            entity.setHomeStay(homeStay);
            entity.setTienIch(ti);
            return entity;
        }).toList();

        tienIchHomeStayRepository.saveAll(entities);
    }

    private void updateDichVu(HomeStayDTO dto, HomeStay homeStay) {
        if (!Boolean.TRUE.equals(dto.getCapNhatDichVuHS())) return;

        homeStayDichVuRepository.deleteByHomeStay_Id(homeStay.getId());
        List<Long> ids = dto.getDanhSachDichVuHS();
        if (ids == null || ids.isEmpty()) return;

        List<DichVu> dichVuList = dichVuRepository.findAllById(ids);
        if (dichVuList.size() != ids.size()) {
            throw new RuntimeException("Một hoặc nhiều dịch vụ không tồn tại!");
        }

        List<HomeStayDichVu> entities = dichVuList.stream().map(dv -> {
            HomeStayDichVu entity = new HomeStayDichVu();
            entity.setHomeStay(homeStay);
            entity.setDichVu(dv);
            return entity;
        }).toList();

        homeStayDichVuRepository.saveAll(entities);
    }


    @Override
    public List<HomeStayOptionDTO> layDanhSachHomeStayDaDuyet(String email) {

        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy tài khoản!")
                );

        return homeStayRepository.findHomeStayDaDuyet(
                nguoiDung.getId(),
                TrangThaiHomeStay.DA_DUYET
        );
    }

    @Override
    @Transactional
    public HomeStayDTO layThongTinHomeStay(Long id) {

        HomeStay homeStay = homeStayRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy HomeStay!")
                );

        // Chỉ hiển thị HomeStay đã được duyệt
        if (homeStay.getTrangThaiHomeStay() != TrangThaiHomeStay.DA_DUYET) {
            throw new RuntimeException("HomeStay không tồn tại hoặc chưa được công khai!");
        }

        HomeStayDTO dto = new HomeStayDTO();

        BeanUtils.copyProperties(homeStay, dto);

        dto.setTenTheLoaiHomeStay(
                homeStay.getTheLoaiHomeStay() != null
                        ? homeStay.getTheLoaiHomeStay().getLabel()
                        : null
        );

        dto.setTienIchHienThi(
                homeStay.getTienIchHomeStays()
                        .stream()
                        .map(item -> item.getTienIch().getTenTienIch())
                        .toList()
        );

        dto.setDichVuHienThi(
                homeStay.getHomeStayDichVus()
                        .stream()
                        .map(item -> item.getDichVu().getTenDichVu())
                        .toList()
        );

        dto.setDanhSachHinhAnh(
                homeStay.getHomeStays()
                        .stream()
                        .map(anh -> {
                            HinhAnhHomeStayDTO anhDTO = new HinhAnhHomeStayDTO();

                            anhDTO.setId(anh.getId());
                            anhDTO.setDuongDan(anh.getDuongDan());
                            anhDTO.setLaAnhDaiDien(anh.isLaAnhDaiDien());

                            return anhDTO;
                        })
                        .toList()
        );

        return dto;
    }


    public List<HomeStayDTO> layHomeStayTheoTheLoai(TheLoaiHomeStay theLoai) {

        Pageable pageable = PageRequest.of(0, 4);

        Page<HomeStay> page =
                homeStayRepository.findByTrangThaiHomeStayAndTheLoaiHomeStay(
                        TrangThaiHomeStay.DA_DUYET,
                        theLoai,
                        pageable
                );

        List<HomeStay> danhSachHomeStay = page.getContent();

        // Lấy danh sách mã HomeStay
        List<Long> danhSachMaHomeStay = danhSachHomeStay.stream()
                .map(HomeStay::getId)
                .toList();

        // Lấy giá thấp nhất đang có hiệu lực của các HomeStay
        Map<Long, BigDecimal> mapGiaThapNhat = new HashMap<>();

        if (!danhSachMaHomeStay.isEmpty()) {

            List<Object[]> ketQuaGia =
                    giaPhongRepository.findGiaThapNhatTheoDanhSachHomeStay(
                            danhSachMaHomeStay,
                            TrangThai.DANG_HOAT_DONG,
                            LocalDate.now()
                    );

            mapGiaThapNhat = ketQuaGia.stream()
                    .collect(Collectors.toMap(
                            row -> (Long) row[0],
                            row -> (BigDecimal) row[1]
                    ));
        }

        Map<Long, BigDecimal> finalMapGiaThapNhat = mapGiaThapNhat;

        return danhSachHomeStay.stream()
                .map(hs -> chuyenHomeStaySangDTO(
                        hs,
                        finalMapGiaThapNhat.get(hs.getId())
                ))
                .toList();
    }


    private HomeStayDTO chuyenHomeStaySangDTO(
            HomeStay homeStay,
            BigDecimal giaThapNhat
    ) {
        HomeStayDTO dto = new HomeStayDTO();
        BeanUtils.copyProperties(homeStay, dto);

        if (homeStay.getTheLoaiHomeStay() != null) {
            dto.setTenTheLoaiHomeStay(homeStay.getTheLoaiHomeStay().getLabel());
        }

        if (homeStay.getNguoiDung() != null) {
            dto.setTenChuHomeStay(homeStay.getNguoiDung().getHoTen());
        }

        dto.setGiaThapNhat(giaThapNhat);

        dto.setDanhSachHinhAnh(
                homeStay.getHomeStays()
                        .stream()
                        .map(anh -> {
                            HinhAnhHomeStayDTO anhDTO = new HinhAnhHomeStayDTO();
                            anhDTO.setId(anh.getId());
                            anhDTO.setDuongDan(anh.getDuongDan());
                            anhDTO.setLaAnhDaiDien(anh.isLaAnhDaiDien());
                            return anhDTO;
                        })
                        .toList()
        );

        dto.setTienIchHienThi(
                homeStay.getTienIchHomeStays()
                        .stream()
                        .filter(item -> item.getTienIch() != null)
                        .map(item -> item.getTienIch().getTenTienIch())
                        .toList()
        );

        dto.setDichVuHienThi(
                homeStay.getHomeStayDichVus()
                        .stream()
                        .filter(item -> item.getDichVu() != null)
                        .map(item -> item.getDichVu().getTenDichVu())
                        .toList()
        );

        return dto;
    }


    @Override
    @Transactional(readOnly = true)
    public Page<HomeStayDTO> timKiemHomeStay(
            String tinhThanh,
            TheLoaiHomeStay theLoai,
            int trang,
            int kichThuoc
    ) {

        if (tinhThanh == null || tinhThanh.isBlank()) {
            throw new RuntimeException(
                    "Vui lòng chọn tỉnh/thành phố!"
            );
        }

        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        Page<HomeStay> homeStays =
                homeStayRepository.timKiemHomeStayTheoTinhThanh(
                        tinhThanh.trim(),
                        theLoai,
                        TrangThaiHomeStay.DA_DUYET,
                        pageable
                );

        // Lấy mã HomeStay trong trang hiện tại
        List<Long> danhSachMaHomeStay = homeStays.getContent()
                .stream()
                .map(HomeStay::getId)
                .toList();

        // Lấy giá thấp nhất đang có hiệu lực
        Map<Long, BigDecimal> mapGiaThapNhat = new HashMap<>();

        if (!danhSachMaHomeStay.isEmpty()) {

            List<Object[]> ketQuaGia =
                    giaPhongRepository.findGiaThapNhatTheoDanhSachHomeStay(
                            danhSachMaHomeStay,
                            TrangThai.DANG_HOAT_DONG,
                            LocalDate.now()
                    );

            mapGiaThapNhat = ketQuaGia.stream()
                    .collect(Collectors.toMap(
                            row -> (Long) row[0],
                            row -> (BigDecimal) row[1]
                    ));
        }

        Map<Long, BigDecimal> finalMapGia = mapGiaThapNhat;

        return homeStays.map(homeStay ->
                chuyenHomeStaySangDTO(
                        homeStay,
                        finalMapGia.get(homeStay.getId())
                )
        );
    }



    @Override
    public Page<HomeStayDTO> layDanhSachHomeStayKhamPha(
            int trang,
            int kichThuoc
    ) {
        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        // Chỉ lấy HomeStay đã được Admin duyệt
        Page<HomeStay> homeStays =
                homeStayRepository.findByTrangThaiHomeStay(
                        TrangThaiHomeStay.DA_DUYET,
                        pageable
                );

        // Lấy danh sách mã HomeStay
        List<Long> danhSachMaHomeStay = homeStays.getContent()
                .stream()
                .map(HomeStay::getId)
                .toList();

        // Lấy giá thấp nhất đang có hiệu lực
        Map<Long, BigDecimal> mapGiaThapNhat = new HashMap<>();

        if (!danhSachMaHomeStay.isEmpty()) {
            List<Object[]> ketQuaGia =
                    giaPhongRepository.findGiaThapNhatTheoDanhSachHomeStay(
                            danhSachMaHomeStay,
                            TrangThai.DANG_HOAT_DONG,
                            LocalDate.now()
                    );

            mapGiaThapNhat = ketQuaGia.stream()
                    .collect(Collectors.toMap(
                            row -> (Long) row[0],
                            row -> (BigDecimal) row[1]
                    ));
        }

        Map<Long, BigDecimal> finalMapGia = mapGiaThapNhat;

        return homeStays.map(homeStay ->
                chuyenHomeStaySangDTO(
                        homeStay,
                        finalMapGia.get(homeStay.getId())
                )
        );
    }

}
