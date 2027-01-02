package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.*;
import com.hoainhi.staywise.entities.HoSoChuHomeStay;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.TrangThaiUser;
import com.hoainhi.staywise.enums.TrangThaiXacMinh;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.HoSoChuHomeStayRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.dtos.HoSoChuHomeStayResponseDTO;
import com.hoainhi.staywise.dtos.NguoiDungResponseDTO;
import com.hoainhi.staywise.services.NguoiDungService;
import com.hoainhi.staywise.services.ThongBaoService;
import com.hoainhi.staywise.services.cloudinary.CloudinaryService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class NguoiDungServiceImpl implements NguoiDungService {
    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    @Autowired
    private HoSoChuHomeStayRepository hoSoChuHomeStayRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private ThongBaoServiceImpl thongBaoService;

    @Autowired
    private PasswordEncoder passwordEncoder;


    @Override
    @Transactional
    public void capNhatThongTin(String email, NguoiDungDTO dto) throws IOException {

        NguoiDung nd = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        nd.setHoTen(dto.getHoTen());

        nd.setSoDienThoai(
                dto.getSoDienThoai() == null || dto.getSoDienThoai().isBlank()
                        ? null
                        : dto.getSoDienThoai()
        );

        if (dto.getAnhDaiDien() != null && !dto.getAnhDaiDien().isEmpty()) {
            nd.setAnhDaiDien(
                    cloudinaryService.taiAnh(dto.getAnhDaiDien())
            );
        }

        boolean thayDoiGiayTo =
                (dto.getAnhCCCDMatTruoc() != null && !dto.getAnhCCCDMatTruoc().isEmpty())
                        || (dto.getAnhCCCDMatSau() != null && !dto.getAnhCCCDMatSau().isEmpty())
                        || (dto.getAnhGiayPhepKinhDoanh() != null && !dto.getAnhGiayPhepKinhDoanh().isEmpty());

        if (thayDoiGiayTo) {

            if (nd.getVaiTro() != VaiTro.OWNER) {
                throw new RuntimeException("Chỉ chủ HomeStay mới được cập nhật giấy tờ xác minh");
            }

            HoSoChuHomeStay hoSo = hoSoChuHomeStayRepository
                    .findByNguoiDung_Id(nd.getId())
                    .orElseGet(() -> {
                        // Nếu chưa có hồ sơ thì tạo mới
                        HoSoChuHomeStay hs = new HoSoChuHomeStay();
                        hs.setNguoiDung(nd);
                        return hs;
                    });

            // CCCD mặt trước
            if (dto.getAnhCCCDMatTruoc() != null
                    && !dto.getAnhCCCDMatTruoc().isEmpty()) {

                hoSo.setAnhCCCDMatTruoc(
                        cloudinaryService.taiAnh(dto.getAnhCCCDMatTruoc())
                );
            }

            if (dto.getAnhCCCDMatSau() != null
                    && !dto.getAnhCCCDMatSau().isEmpty()) {

                hoSo.setAnhCCCDMatSau(
                        cloudinaryService.taiAnh(dto.getAnhCCCDMatSau())
                );
            }

            if (dto.getAnhGiayPhepKinhDoanh() != null
                    && !dto.getAnhGiayPhepKinhDoanh().isEmpty()) {

                hoSo.setAnhGiayPhepKinhDoanh(
                        cloudinaryService.taiAnh(dto.getAnhGiayPhepKinhDoanh())
                );
            }

            hoSo.setTrangThaiXacMinh(TrangThaiXacMinh.CHO_XAC_MINH);
            hoSo.setNgayXacMinh(null);
            hoSo.setLyDoTuChoiXacMinh(null);

            hoSoChuHomeStayRepository.save(hoSo);
        }


        nguoiDungRepository.save(nd);
    }



    @Override
    public NguoiDungResponseDTO layThongTin(String email) {

        NguoiDung nd = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy người dùng"));

        NguoiDungResponseDTO dto = new NguoiDungResponseDTO();

        dto.setId(nd.getId());
        dto.setHoTen(nd.getHoTen());
        dto.setEmail(nd.getEmail());
        dto.setSoDienThoai(nd.getSoDienThoai());
        dto.setAnhDaiDien(nd.getAnhDaiDien());


        if (nd.getVaiTro() == VaiTro.OWNER) {

            HoSoChuHomeStay hoSo = hoSoChuHomeStayRepository
                    .findByNguoiDung_Id(nd.getId())
                    .orElse(null);

            if (hoSo != null) {

                dto.setAnhCCCDMatTruoc(
                        hoSo.getAnhCCCDMatTruoc()
                );

                dto.setAnhCCCDMatSau(
                        hoSo.getAnhCCCDMatSau()
                );

                dto.setAnhGiayPhepKinhDoanh(
                        hoSo.getAnhGiayPhepKinhDoanh()
                );

                dto.setTrangThaiXacMinh(
                        hoSo.getTrangThaiXacMinh()
                );

                dto.setLyDoTuChoiXacMinh(
                        hoSo.getLyDoTuChoiXacMinh()
                );
            }
        }

        return dto;
    }


    @Override
    public void capNhatAnhDaiDien(String email, MultipartFile anhDaiDien) throws IOException {
        NguoiDung nd = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng"));

        if (anhDaiDien == null || anhDaiDien.isEmpty()) {
            throw new RuntimeException("Vui lòng chọn ảnh đại diện");
        }

        String urlAnh = cloudinaryService.taiAnh(anhDaiDien);

        nd.setAnhDaiDien(urlAnh);

        nguoiDungRepository.save(nd);
    }


    @Override
    public Page<NguoiDungResponseDTO> getDanhSachOwner(
            String tuKhoa,
            int trang,
            int kichThuoc
    ) {


        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );


        Page<NguoiDung> owners;

        if (tuKhoa == null || tuKhoa.trim().isEmpty()) {

            owners = nguoiDungRepository.findByVaiTro(
                    VaiTro.OWNER,
                    pageable
            );

        } else {

            owners = nguoiDungRepository.findByVaiTroAndHoTenContainingIgnoreCase(
                    VaiTro.OWNER,
                    tuKhoa.trim(),
                    pageable
            );
        }


        return owners.map(owner -> {

            NguoiDungResponseDTO response = new NguoiDungResponseDTO();

            response.setId(owner.getId());
            response.setHoTen(owner.getHoTen());
            response.setEmail(owner.getEmail());
            response.setSoDienThoai(owner.getSoDienThoai());
            response.setAnhDaiDien(owner.getAnhDaiDien());

            // Lấy hồ sơ chủ HomeStay
            HoSoChuHomeStay hoSo = hoSoChuHomeStayRepository
                    .findByNguoiDung_Id(owner.getId())
                    .orElse(null);

            if (hoSo != null) {

                response.setAnhCCCDMatTruoc(
                        hoSo.getAnhCCCDMatTruoc()
                );

                response.setAnhCCCDMatSau(
                        hoSo.getAnhCCCDMatSau()
                );

                response.setAnhGiayPhepKinhDoanh(
                        hoSo.getAnhGiayPhepKinhDoanh()
                );

                response.setTrangThaiXacMinh(
                        hoSo.getTrangThaiXacMinh()
                );

                response.setLyDoTuChoiXacMinh(
                        hoSo.getLyDoTuChoiXacMinh()
                );
            }

            return response;
        });
    }

    @Override
    @Transactional
    public void capNhatTrangThaiXacMinh(
            Long maNguoiDung,
            CapNhatTrangThaiXacMinhDTO dto) {

        HoSoChuHomeStay hoSo = hoSoChuHomeStayRepository
                .findByNguoiDung_Id(maNguoiDung)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy hồ sơ chủ HomeStay"));

        if (dto.getTrangThaiXacMinh() == null) {
            throw new RuntimeException("Vui lòng chọn trạng thái xác minh");
        }

        if (dto.getTrangThaiXacMinh() == TrangThaiXacMinh.TU_CHOI) {

            if (dto.getLyDoTuChoiXacMinh() == null
                    || dto.getLyDoTuChoiXacMinh().isBlank()) {
                throw new RuntimeException("Vui lòng nhập lý do từ chối");
            }

            hoSo.setLyDoTuChoiXacMinh(
                    dto.getLyDoTuChoiXacMinh().trim()
            );

        } else {
            hoSo.setLyDoTuChoiXacMinh(null);
        }

        hoSo.setTrangThaiXacMinh(dto.getTrangThaiXacMinh());
        hoSo.setNgayXacMinh(LocalDateTime.now());

        hoSoChuHomeStayRepository.save(hoSo);

        if (dto.getTrangThaiXacMinh() == TrangThaiXacMinh.TU_CHOI) {

            thongBaoService.taoThongBao(
                    hoSo.getNguoiDung(),
                    "Hồ sơ xác minh của bạn đã bị từ chối. Lý do: "
                            + hoSo.getLyDoTuChoiXacMinh(),
                    "/tai-khoan"
            );

        } else if (dto.getTrangThaiXacMinh() == TrangThaiXacMinh.DA_XAC_MINH) {

            thongBaoService.taoThongBao(
                    hoSo.getNguoiDung(),
                    "Hồ sơ chủ HomeStay của bạn đã được xác minh thành công.",
                    "/tai-khoan"
            );
        }
    }

    @Override
    public HoSoChuHomeStayResponseDTO getHoSoTheoNguoiDung(Long maNguoiDung) {
        HoSoChuHomeStay hoSo = hoSoChuHomeStayRepository
                .findByNguoiDung_Id(maNguoiDung)
                .orElse(null);

        HoSoChuHomeStayResponseDTO response = new HoSoChuHomeStayResponseDTO();

        if (hoSo == null) {
            response.setTrangThaiXacMinh(TrangThaiXacMinh.CHUA_XAC_MINH);
            return response;
        }

        response.setTrangThaiXacMinh(hoSo.getTrangThaiXacMinh());
        response.setLyDoTuChoiXacMinh(hoSo.getLyDoTuChoiXacMinh());

        return response;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<NguoiDungResponseDTO> timKiemNguoiDung(
            String tuKhoa,
            VaiTro vaiTro,
            TrangThaiUser trangThai,
            int trang,
            int kichThuoc
    ) {
        String keyword = (tuKhoa == null || tuKhoa.trim().isEmpty()) ? null : tuKhoa.trim();

        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        Page<NguoiDung> danhSach = nguoiDungRepository.timKiemNguoiDung(
                keyword,
                vaiTro,
                trangThai,
                pageable
        );

        return danhSach.map(nd -> {
            NguoiDungResponseDTO dto = new NguoiDungResponseDTO();

            dto.setId(nd.getId());
            dto.setHoTen(nd.getHoTen());
            dto.setEmail(nd.getEmail());
            dto.setSoDienThoai(nd.getSoDienThoai());
            dto.setAnhDaiDien(nd.getAnhDaiDien());
            dto.setVaiTro(nd.getVaiTro());
            dto.setTrangThaiUser(nd.getTrangThaiUser());
            dto.setNgayTao(nd.getNgayTao());

            HoSoChuHomeStay hoSo = nd.getHoSoChuHomeStay();
            if (hoSo != null) {
                dto.setAnhCCCDMatTruoc(hoSo.getAnhCCCDMatTruoc());
                dto.setAnhCCCDMatSau(hoSo.getAnhCCCDMatSau());
                dto.setAnhGiayPhepKinhDoanh(hoSo.getAnhGiayPhepKinhDoanh());
                dto.setTrangThaiXacMinh(hoSo.getTrangThaiXacMinh());
                dto.setLyDoTuChoiXacMinh(hoSo.getLyDoTuChoiXacMinh());
            }

            return dto;
        });
    }

    @Override
    public void capNhatTrangThaiUser(Long id, CapNhatTrangThaiUserDTO dto) {
        NguoiDung nguoiDung = nguoiDungRepository.findById(id) .orElseThrow(() ->
                new RuntimeException("Không tìm thấy người dùng"));

        TrangThaiUser trangThaiMoi = dto.getTrangThaiUser();


        if (nguoiDung.getTrangThaiUser() == TrangThaiUser.DA_XOA) {
            throw new RuntimeException(
                    "Không thể cập nhật tài khoản đã bị xóa");
        }


        if (trangThaiMoi != TrangThaiUser.BI_KHOA
                && trangThaiMoi != TrangThaiUser.DANG_HOAT_DONG) {
            throw new RuntimeException(
                    "Trạng thái cập nhật không hợp lệ");
        }

        nguoiDung.setTrangThaiUser(trangThaiMoi);

        nguoiDungRepository.save(nguoiDung);
    }

    @Override
    @Transactional
    public void doiMatKhau(String email, DoiMatKhauDTO dto) {
        NguoiDung nd = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Không tìm thấy người dùng"
                ));

        if (nd.getMatKhau() == null || nd.getMatKhau().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Tài khoản đăng nhập bằng Google không hỗ trợ đổi mật khẩu tại đây"
            );
        }

        if (!passwordEncoder.matches(dto.getMatKhauCu(), nd.getMatKhau())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mật khẩu hiện tại không chính xác"
            );
        }

        if (!dto.getMatKhauMoi().equals(dto.getXacNhanMatKhau())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mật khẩu xác nhận không khớp"
            );
        }

        if (passwordEncoder.matches(dto.getMatKhauMoi(), nd.getMatKhau())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Mật khẩu mới phải khác mật khẩu hiện tại"
            );
        }

        nd.setMatKhau(passwordEncoder.encode(dto.getMatKhauMoi()));
        nguoiDungRepository.save(nd);
    }

}
