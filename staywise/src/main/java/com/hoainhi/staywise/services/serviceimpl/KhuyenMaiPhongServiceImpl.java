package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.KhuyenMaiPhongDTO;
import com.hoainhi.staywise.entities.KhuyenMaiPhong;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.LoaiGiam;
import com.hoainhi.staywise.enums.TrangThaiKhuyenMai;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.KhuyenMaiPhongRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.services.KhuyenMaiPhongService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class KhuyenMaiPhongServiceImpl implements KhuyenMaiPhongService {
    @Autowired
    private KhuyenMaiPhongRepository khuyenMaiPhongRepository;

    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Override
    public String saveKhuyenMai(KhuyenMaiPhongDTO khuyenMaiPhongDTO, Long maHomeStay) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getPrincipal().equals("anonymousUser")) {
            throw new RuntimeException("Vui lòng đăng nhập!");
        }
        String email = authentication.getName();

        NguoiDung nguoiDung = nguoiDungRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy người dùng!")
                );

        if (nguoiDung.getVaiTro() != VaiTro.ADMIN
                && nguoiDung.getVaiTro() != VaiTro.OWNER) {
            throw new RuntimeException(
                    "Bạn không có quyền tạo chương trình giảm giá!"
            );
        }


        if (maHomeStay == null) {
            throw new RuntimeException("Vui lòng chọn HomeStay!");
        }


        Phong phong = phongRepository.findById(khuyenMaiPhongDTO.getMaPhong())
                .orElseThrow(() ->
                        new RuntimeException("Không tìm thấy phòng!")
                );


        if (!phong.getHomeStay().getId().equals(maHomeStay)) {
            throw new RuntimeException(
                    "Phòng không thuộc HomeStay đang chọn!"
            );
        }

        if (nguoiDung.getVaiTro().name().equals("OWNER")
                && !phong.getHomeStay().getNguoiDung().getId()
                .equals(nguoiDung.getId())) {

            throw new RuntimeException(
                    "Bạn không có quyền quản lý phòng này!"
            );
        }


        if (khuyenMaiPhongDTO.getNgayBatDau() == null
                || khuyenMaiPhongDTO.getNgayKetThuc() == null) {
            throw new RuntimeException("Vui lòng chọn thời gian giảm giá!");
        }

        if (!khuyenMaiPhongDTO.getNgayBatDau().isBefore(khuyenMaiPhongDTO.getNgayKetThuc())) {
            throw new RuntimeException(
                    "Ngày bắt đầu phải trước ngày kết thúc!"
            );
        }

        if (khuyenMaiPhongDTO.getGiaTriGiam() == null
                || khuyenMaiPhongDTO.getGiaTriGiam().compareTo(BigDecimal.ZERO) <= 0) {
            throw new RuntimeException(
                    "Giá trị giảm phải lớn hơn 0!"
            );
        }

        if (khuyenMaiPhongDTO.getLoaiGiam() == LoaiGiam.PHAN_TRAM
                && khuyenMaiPhongDTO.getGiaTriGiam().compareTo(
                new BigDecimal("100")) > 0) {

            throw new RuntimeException(
                    "Phần trăm giảm không được vượt quá 100%!"
            );
        }

        boolean biTrung =
                khuyenMaiPhongRepository
                        .existsByPhong_IdAndTrangThaiKhuyenMaiAndNgayBatDauLessThanEqualAndNgayKetThucGreaterThanEqual(
                                phong.getId(),
                                TrangThaiKhuyenMai.DANG_HOAT_DONG,
                                khuyenMaiPhongDTO.getNgayKetThuc(),
                                khuyenMaiPhongDTO.getNgayBatDau()
                        );

        if (biTrung) {
            throw new RuntimeException(
                    "Phòng đã có chương trình giảm giá trong khoảng thời gian này!"
            );
        }

        KhuyenMaiPhong khuyenMai = new KhuyenMaiPhong();

        khuyenMai.setTenKhuyenMai(khuyenMaiPhongDTO.getTenKhuyenMai());
        khuyenMai.setLoaiGiam(khuyenMaiPhongDTO.getLoaiGiam());
        khuyenMai.setGiaTriGiam(khuyenMaiPhongDTO.getGiaTriGiam());
        khuyenMai.setNgayBatDau(khuyenMaiPhongDTO.getNgayBatDau());
        khuyenMai.setNgayKetThuc(khuyenMaiPhongDTO.getNgayKetThuc());

        khuyenMai.setTrangThaiKhuyenMai(
                TrangThaiKhuyenMai.DANG_HOAT_DONG
        );

        khuyenMai.setPhong(phong);
        khuyenMai.setNguoiTao(nguoiDung);

        khuyenMaiPhongRepository.save(khuyenMai);

        return "Tạo chương trình giảm giá thành công!";
    }

    @Override
    public List<KhuyenMaiPhongDTO> getKhuyenMaiByHomeStay(Long maHomeStay) {
        return List.of();
    }

    @Scheduled(fixedDelay = 60000)
    @Transactional
    public void tuDongCapNhatKhuyenMaiHetHan() {

        int soLuong = khuyenMaiPhongRepository.capNhatKhuyenMaiHetHan(
                TrangThaiKhuyenMai.DANG_HOAT_DONG,
                TrangThaiKhuyenMai.HET_HAN,
                LocalDateTime.now()
        );

        if (soLuong > 0) {
            System.out.println(
                    "Đã tự động cập nhật " + soLuong + " khuyến mãi hết hạn."
            );
        }
    }


}
