package com.hoainhi.staywise.services.serviceimpl;

import com.hoainhi.staywise.dtos.BieuDoThangDTO;
import com.hoainhi.staywise.dtos.HomeStayChoDuyetDTO;
import com.hoainhi.staywise.dtos.PhanBoKhuVucDTO;
import com.hoainhi.staywise.dtos.ThongKeAdminDTO;
import com.hoainhi.staywise.entities.HomeStay;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.HomeStayRepository;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.AIService;
import com.hoainhi.staywise.services.ThongKeAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ThongKeAdminServiceImpl implements ThongKeAdminService {
    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @Autowired
    private HomeStayRepository homeStayRepository;

    private final AIService aiService;

    public ThongKeAdminDTO getThongKeAdmin(int nam) {

        long tongNguoiDung = nguoiDungRepository.countByVaiTro(VaiTro.USER);
        long tongChuNha = nguoiDungRepository.countByVaiTro(VaiTro.OWNER);
        long tongAdmin = nguoiDungRepository.countByVaiTro(VaiTro.ADMIN);
        long tongTaiKhoan = tongNguoiDung + tongChuNha + tongAdmin;
        long homestayHoatDong = homeStayRepository.countByTrangThaiHomeStay(TrangThaiHomeStay.DA_DUYET);
        long homestayChoDuyet = homeStayRepository.countByTrangThaiHomeStay(TrangThaiHomeStay.CHO_DUYET);

        List<BieuDoThangDTO> tangTruongList = new ArrayList<>();
        for (int i = 1; i <= 12; i++) {
            tangTruongList.add(new BieuDoThangDTO(i, 0, 0, 0));
        }

        List<Object[]> rawNguoiDung = nguoiDungRepository.thongKeNguoiDungTheoThang(nam);
        for (Object[] row : rawNguoiDung) {
            int thang = ((Number) row[0]).intValue();
            VaiTro vaiTro = (VaiTro) row[1];
            long soLuong = ((Number) row[2]).longValue();

            BieuDoThangDTO item = tangTruongList.get(thang - 1);
            if (vaiTro == VaiTro.USER) {
                item.setSoUser(item.getSoUser() + soLuong);
            } else if (vaiTro == VaiTro.OWNER) {
                item.setSoOwner(item.getSoOwner() + soLuong);
            } else if (vaiTro == VaiTro.ADMIN) {
                item.setSoAdmin(item.getSoAdmin() + soLuong);
            }
        }

        List<PhanBoKhuVucDTO> phanBoList = homeStayRepository.thongKeHomestayTheoKhuVuc()
                .stream()
                .map(row -> new PhanBoKhuVucDTO(
                        (String) row[0],
                        ((Number) row[1]).longValue()
                ))
                .toList();

        List<HomeStay> rawChoDuyet = homeStayRepository
                .findTop10ByTrangThaiHomeStayOrderByNgayDangKyDesc(TrangThaiHomeStay.CHO_DUYET);

        List<HomeStayChoDuyetDTO> choDuyetList = rawChoDuyet.stream()
                .map(hs -> HomeStayChoDuyetDTO.builder()
                        .id(hs.getId())
                        .tenHomeStay(hs.getTenHomeStay())
                        .tenChuNha(hs.getNguoiDung() != null ? hs.getNguoiDung().getHoTen() : "")
                        .tinhThanh(hs.getTinhThanh())
                        .phuongXa(hs.getPhuongXa())
                        .ngayDangKy(hs.getNgayDangKy())
                        .build())
                .toList();

        return ThongKeAdminDTO.builder()
                .tongTaiKhoan(tongTaiKhoan)
                .tongNguoiDung(tongNguoiDung)
                .tongChuNha(tongChuNha)
                .tongAdmin(tongAdmin)
                .homestayHoatDong(homestayHoatDong)
                .homestayChoDuyet(homestayChoDuyet)
                .tangTruongNguoiDung(tangTruongList)
                .phanBoHomestay(phanBoList)
                .danhSachChoDuyet(choDuyetList)
                .build();
    }

    public String phanTichThongKeBangAI(int nam) {
        ThongKeAdminDTO data = getThongKeAdmin(nam);

        String prompt = String.format("""
    Bạn là chuyên viên phân tích dữ liệu nội bộ của nền tảng đặt phòng homestay StayWise.
    Hãy dựa vào số liệu năm %d dưới đây để viết một bản tóm tắt điều hành ngắn gọn gồm 3-4 dòng.

    Yêu cầu định dạng & giọng văn (bắt buộc):
    - KHÔNG chào hỏi, KHÔNG tự giới thiệu, đi thẳng vào nội dung phân tích.
    - KHÔNG sử dụng ký tự Markdown (*, **, #). Dùng dấu gạch ngang đầu dòng (-) cho từng ý.
    - Giọng văn khách quan, chuyên nghiệp, súc tích, đúng thực tế số liệu (không dùng từ hoa mỹ hay khen ngợi quá mức).
    - Mỗi ý tối đa 1-2 câu, có dẫn chứng con số cụ thể.

    Số liệu:
    - Tổng tài khoản (tất cả vai trò): %d
    - Tổng khách hàng (USER): %d
    - Tổng chủ homestay (OWNER): %d
    - Tổng quản trị viên (ADMIN): %d
    - Homestay đang hoạt động: %d
    - Homestay đang chờ duyệt: %d
    - Tăng trưởng tài khoản theo tháng: %s
    - Phân bổ homestay theo tỉnh/thành: %s

    Nội dung cần bám sát: xu hướng tăng trưởng, mức độ tập trung nguồn cung theo khu vực, tình trạng tồn đọng kiểm duyệt và 1 đề xuất hành động ngắn gọn.
    """,
                nam,
                data.getTongTaiKhoan(),
                data.getTongNguoiDung(),
                data.getTongChuNha(),
                data.getTongAdmin(),
                data.getHomestayHoatDong(),
                data.getHomestayChoDuyet(),
                data.getTangTruongNguoiDung().toString(),
                data.getPhanBoHomestay().toString()
        );


        try {
            return aiService.askAi(prompt);
        } catch (Exception e) {
            return "Không thể phân tích bằng AI lúc này: " + e.getMessage();
        }
    }
}
