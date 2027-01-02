package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.GiaPhongDTO;
import com.hoainhi.staywise.entities.DuDoanGia;
import com.hoainhi.staywise.entities.GiaPhong;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.entities.Phong;
import com.hoainhi.staywise.enums.TrangThai;
import com.hoainhi.staywise.reponsitories.DuDoanGiaRepository;
import com.hoainhi.staywise.reponsitories.GiaPhongRepository;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.reponsitories.PhongRepository;
import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.GiaPhongService;
import com.hoainhi.staywise.validations.CapNhat;
import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import jakarta.validation.groups.Default;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class GiaPhongServiceImpl implements GiaPhongService {
    @Autowired
    private GiaPhongRepository giaPhongRepository;

    @Autowired
    private PhongRepository phongRepository;

    @Autowired
    private Validator validator;

    @Autowired
    private AIService aiService;

    @Value("${spring.ai.openai.chat.options.model}")
    private String aiModelVersion;

    @Autowired
    private DuDoanGiaRepository duDoanGiaRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    private NguoiDung layOwnerHienTai() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Vui lòng đăng nhập");
        }
        return nguoiDungRepository.findByEmail(auth.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Không tìm thấy người dùng"));
    }

    private void kiemTraQuyenHomeStay(HomeStay homeStay, NguoiDung owner) {
        if (homeStay == null || homeStay.getNguoiDung() == null
                || !Objects.equals(homeStay.getNguoiDung().getId(), owner.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Bạn không có quyền quản lý giá của HomeStay này"
            );
        }
    }

    @Override
    public String saveGiaPhong(GiaPhongDTO giaPhongDTO) {
        NguoiDung owner = layOwnerHienTai();
        boolean themMoi= giaPhongDTO.getId() == null;

        Set<ConstraintViolation<GiaPhongDTO>> violations =
                themMoi
                        ? validator.validate(giaPhongDTO, Default.class, ThemMoi.class)
                        : validator.validate(giaPhongDTO, Default.class, CapNhat.class);

        if (!violations.isEmpty()) {
            String message = violations.stream()
                    .map(ConstraintViolation::getMessage)
                    .collect(Collectors.joining(", "));
            throw new ConstraintViolationException(message, violations);
        }

        GiaPhong giaPhong;

        if(themMoi){
            giaPhong = new GiaPhong();
            giaPhong.setTrangThai(TrangThai.DANG_HOAT_DONG);

        }else {
            giaPhong = giaPhongRepository.findById(giaPhongDTO.getId()).orElseThrow(() ->
                    new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giá phòng"));
            kiemTraQuyenHomeStay(giaPhong.getPhong().getHomeStay(), owner);
        }
        if (giaPhongDTO.getMaPhong() != null) {
            Phong phong = phongRepository.findById(giaPhongDTO.getMaPhong())
                    .orElseThrow(() ->
                            new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng"));
            kiemTraQuyenHomeStay(phong.getHomeStay(), owner);
            giaPhong.setPhong(phong);
        }

        if (giaPhongDTO.getGiaPhong() != null) {
            if (giaPhongDTO.getGiaPhong().compareTo(BigDecimal.ZERO) <= 0) {
                return "Giá phòng phải lớn hơn 0";
            }
            giaPhong.setGiaPhong(giaPhongDTO.getGiaPhong());
        }


        if (giaPhongDTO.getNgayBatDau() != null) {
            giaPhong.setNgayBatDau(giaPhongDTO.getNgayBatDau());
        }


        if (giaPhongDTO.getNgayKetThuc() != null) {
            giaPhong.setNgayKetThuc(giaPhongDTO.getNgayKetThuc());
        }

        if (giaPhong.getNgayBatDau() != null
                && giaPhong.getNgayKetThuc() != null
                && !giaPhong.getNgayKetThuc()
                .isAfter(giaPhong.getNgayBatDau())) {
            return "Ngày kết thúc phải sau ngày bắt đầu";
        }

        giaPhongRepository.save(giaPhong);
        return themMoi ? "Them thong tin thanh cong" : "Cap nhat thong tin thanh cong";
    }

    @Override
    public Page<GiaPhongDTO> showAllGiaPhong(
            String tuKhoa,
            int trang,
            int kichThuoc,
            Long maHomeStay
    ) {
        Pageable pageable = PageRequest.of(
                trang,
                kichThuoc,
                Sort.by("id").descending()
        );

        if (maHomeStay == null) {
            throw new RuntimeException("Vui lòng chọn HomeStay!");
        }

        NguoiDung owner = layOwnerHienTai();
        HomeStay homeStay = homeStayRepository.findById(maHomeStay)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy HomeStay"));
        kiemTraQuyenHomeStay(homeStay, owner);

        Page<GiaPhong> pageGiaPhong =
                giaPhongRepository.findByPhong_HomeStay_IdAndPhong_TenPhongContainingIgnoreCaseAndTrangThaiNot(
                maHomeStay,
                tuKhoa == null ? "" : tuKhoa.trim(),
                TrangThai.DA_XOA,
                pageable
        );

        return pageGiaPhong.map(giaPhong -> {
            GiaPhongDTO dto = new GiaPhongDTO();

            dto.setId(giaPhong.getId());
            dto.setMaPhong(giaPhong.getPhong().getId());
            dto.setTenPhong(giaPhong.getPhong().getTenPhong());
            dto.setGiaPhong(giaPhong.getGiaPhong());
            dto.setNgayBatDau(giaPhong.getNgayBatDau());
            dto.setNgayKetThuc(giaPhong.getNgayKetThuc());

            return dto;
        });
    }

    @Override
    public void xoa(Long id) {
        NguoiDung owner = layOwnerHienTai();
        GiaPhong giaPhong = giaPhongRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy giá phòng"));
        kiemTraQuyenHomeStay(giaPhong.getPhong().getHomeStay(), owner);
        giaPhong.setTrangThai(TrangThai.DA_XOA);
        giaPhongRepository.save(giaPhong);
    }

    @Override
    public List<GiaPhongDTO> getGiaPhongByMaPhong(Long maPhong) {
        NguoiDung owner = layOwnerHienTai();
        Phong phong = phongRepository.findById(maPhong)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Không tìm thấy phòng"));
        kiemTraQuyenHomeStay(phong.getHomeStay(), owner);
        List<GiaPhong> danhSachGiaPhong = giaPhongRepository.findByPhong_IdOrderByNgayBatDauAsc(maPhong);
        return danhSachGiaPhong.stream().map(giaPhong -> {
            GiaPhongDTO dto = new GiaPhongDTO();

            dto.setId(giaPhong.getId());
            dto.setMaPhong(giaPhong.getPhong().getId());
            dto.setTenPhong(giaPhong.getPhong().getTenPhong());
            dto.setGiaPhong(giaPhong.getGiaPhong());
            dto.setNgayBatDau(giaPhong.getNgayBatDau());
            dto.setNgayKetThuc(giaPhong.getNgayKetThuc());

            return dto;
        }).toList();
    }

    @Override
    public String getDuLieuAI(GiaPhongDTO giaPhongDTO) {
        Phong phong = phongRepository.findById(giaPhongDTO.getMaPhong())
                .orElseThrow(() -> new RuntimeException("Không tìm thấy phòng với ID: " + giaPhongDTO.getMaPhong()));
        kiemTraQuyenHomeStay(phong.getHomeStay(), layOwnerHienTai());

        String thongTinGiuong = (phong.getChiTietGiuongs() != null && !phong.getChiTietGiuongs().isEmpty())
                ? phong.getChiTietGiuongs().stream()
                .map(g -> g.getSoLuong() + " " + g.getLoaiGiuong())
                .collect(Collectors.joining(", "))
                : "Chưa cập nhật";


        String thongTinSoNguoi = (phong.getSoNguois() != null && !phong.getSoNguois().isEmpty())
                ? phong.getSoNguois().stream()
                .map(s -> s.getSoLuong() + " " + s.getTheLoaiNguoi())
                .collect(Collectors.joining(", "))
                : "Tiêu chuẩn 2 khách";


        HomeStay homeStay = phong.getHomeStay();
        String tenHomeStay = homeStay != null ? homeStay.getTenHomeStay() : "Không rõ";
        String diaChi = homeStay != null ? homeStay.getDiaChi() : "Việt Nam";


        String thoiGianApDung = (giaPhongDTO.getNgayBatDau() != null && giaPhongDTO.getNgayKetThuc() != null)
                ? "Từ " + giaPhongDTO.getNgayBatDau().toLocalDate() + " đến " + giaPhongDTO.getNgayKetThuc().toLocalDate()
                : "Ngày thường (quanh năm)";

        // 5. Xây dựng Prompt hoàn chỉnh
        String prompt = """
            Bạn là chuyên gia định giá bất động sản lưu trú và quản lý doanh thu (Revenue Management) cho hệ thống đặt phòng homestay tại Việt Nam.

            Nhiệm vụ của bạn là phân tích thông tin chi tiết của một phòng nghỉ dưới đây và đưa ra mức giá thuê đề xuất hợp lý cho 1 đêm (tính bằng VNĐ), kèm theo phần giải thích rõ ràng, thuyết phục cho chủ nhà.

            THÔNG TIN PHÒNG CẦN ĐỊNH GIÁ:
            - Tên homestay: %s
            - Địa chỉ / Khu vực: %s
            - Tên phòng: %s
            - Loại phòng: %s
            - Diện tích: %s m²
            - Thông tin giường: %s
            - Sức chứa khách: %s
            - Thời gian dự kiến áp dụng giá: %s
            - Mô tả chi tiết: %s

            QUY TẮC ĐỊNH GIÁ:
            1. Dựa trên mặt bằng giá thị trường thực tế tại địa chỉ/khu vực được cung cấp.
            2. Cân nhắc các yếu tố cộng thêm giá trị: diện tích lớn, sức chứa nhiều người, loại phòng cao cấp, tiện nghi/view nổi bật trong mô tả, hoặc thời gian áp dụng rơi vào cuối tuần/mùa cao điểm.
            3. Cân nhắc các yếu tố làm giảm giá: diện tích nhỏ, tiện nghi cơ bản.
            4. Giá đề xuất phải được làm tròn đến hàng nghìn hoặc chục nghìn VNĐ (ví dụ: 650000, 1250000).

            ĐỊNH DẠNG ĐẦU RA (BẮT BUỘC):
            Chỉ trả về duy nhất một đối tượng JSON hợp lệ, TUYỆT ĐỐI không bọc trong markdown (```json), không lời chào hay văn bản giải thích bên ngoài. Cấu trúc JSON như sau:
            {
              "predictedPrice": <số nguyên VNĐ>,
              "currency": "VND",
              "priceRange": {
                "min": <số nguyên VNĐ - mức giá thấp nhất cạnh tranh>,
                "max": <số nguyên VNĐ - mức giá cao nhất vào cuối tuần/cao điểm>
              },
              "analysis": "<Đoạn văn ngắn gọn 3-5 câu phân tích rõ các yếu tố chính giúp định ra mức giá này theo giọng văn tự nhiên, dễ hiểu cho chủ nhà>"
            }
            """.formatted(
                tenHomeStay,
                diaChi,
                phong.getTenPhong() != null ? phong.getTenPhong() : "Phòng tiêu chuẩn",
                phong.getLoaiPhong() != null ? phong.getLoaiPhong().name() : "STANDARD",
                phong.getDienTich() != null ? phong.getDienTich().toPlainString() : "Chưa rõ",
                thongTinGiuong,
                thongTinSoNguoi,
                thoiGianApDung,
                phong.getMoTa() != null ? phong.getMoTa() : "Không có mô tả thêm"
        );

        String ketQua = aiService.askAi(prompt)
                .replaceAll("```json", "")
                .replaceAll("```", "")
                .trim();

        try {
            ObjectMapper mapper = new ObjectMapper();
            JsonNode node = mapper.readTree(ketQua);

            DuDoanGia duDoanGia = new DuDoanGia();
            duDoanGia.setPhong(phong);
            duDoanGia.setNgayDuDoan(LocalDateTime.now());
            duDoanGia.setGiaDuDoan(new BigDecimal(node.get("predictedPrice").asText()));
            duDoanGia.setDoTinCay(node.has("confidence")
                    ? new BigDecimal(node.get("confidence").asText())
                    : new BigDecimal("85.00"));
            duDoanGia.setNgayApDung(giaPhongDTO.getNgayBatDau() != null
                    ? giaPhongDTO.getNgayBatDau().toLocalDate()
                    : LocalDate.now());
            duDoanGia.setPhienBan(aiModelVersion);
            duDoanGia.setNgayTao(LocalDateTime.now());

            duDoanGiaRepository.save(duDoanGia);
        } catch (Exception e) {

            System.err.println("Lỗi lưu lịch sử DuDoanGia: " + e.getMessage());
        }

        return ketQua;
    }
}
