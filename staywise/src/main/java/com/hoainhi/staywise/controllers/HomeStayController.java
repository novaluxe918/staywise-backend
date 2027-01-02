package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.DiemDenNoiBatResponse;
import com.hoainhi.staywise.dtos.HomeStayDTO;
import com.hoainhi.staywise.dtos.HomeStayOptionDTO;
import com.hoainhi.staywise.dtos.TheLoaiHomeStayResponse;
import com.hoainhi.staywise.entities.NguoiDung;
import com.hoainhi.staywise.enums.TheLoaiHomeStay;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.reponsitories.NguoiDungRepository;
import com.hoainhi.staywise.services.serviceimpl.HinhAnhHomeStaySeviceImpl;
import com.hoainhi.staywise.services.serviceimpl.HomeStayServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/homestay")
public class HomeStayController {
    @Autowired
    private HomeStayServiceImpl homeStayService;

    @Autowired
    private HinhAnhHomeStaySeviceImpl hinhAnhHomeStaySevice;

    @Autowired
    private NguoiDungRepository nguoiDungRepository;

    @GetMapping("/timKiem")
    public ResponseEntity<?> showAllHomeStay(@RequestParam(defaultValue = "") String tuKhoa,
                                             @RequestParam(defaultValue = "0") int trang,
                                             @RequestParam(defaultValue = "5") int kichThuoc){
        Page<HomeStayDTO> homeStays = homeStayService.showAll(tuKhoa, trang, kichThuoc);
        return ResponseEntity.ok(homeStays);
    }


    @PostMapping(value = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> save(
            @ModelAttribute HomeStayDTO dto,
            @RequestParam(value = "files", required = false)
            List<MultipartFile> files, Authentication authentication
           ) {


        try {
            if(authentication == null || !authentication.isAuthenticated()){
                 return ResponseEntity.status(401).body("Vui long dang nhap");
            }
            String email = authentication.getName();
            NguoiDung chuHomeStay = nguoiDungRepository.findByEmail(email).orElseThrow(() -> new RuntimeException(
                    "Không tìm thấy người dùng!"
            ));

            if(chuHomeStay.getVaiTro() != VaiTro.OWNER){
                return ResponseEntity.status(403).body("Ban khong co quyen dang ky homestay");
            }


              Long maChuHomeStay = chuHomeStay.getId();

            String message = homeStayService.saveHomeStay(
                    dto,
                    files,
                    maChuHomeStay
            );

            return ResponseEntity.ok(message);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }


    @GetMapping("/theloai")
    public List<TheLoaiHomeStayResponse> getAll() {

        return Arrays.stream(TheLoaiHomeStay.values())
                .map(item -> new TheLoaiHomeStayResponse(
                        item.name(),
                        item.getLabel()
                ))
                .toList();
    }


    @PreAuthorize("hasRole('OWNER')")
    @GetMapping("/da-duyet")
    public ResponseEntity<?> layDanhSachHomeStayDaDuyet(
            Authentication authentication
    ) {

        if (authentication == null ||
                !authentication.isAuthenticated()) {

            return ResponseEntity.status(401)
                    .body("Vui lòng đăng nhập!");
        }

        List<HomeStayOptionDTO> danhSach =
                homeStayService.layDanhSachHomeStayDaDuyet(
                        authentication.getName()
                );

        return ResponseEntity.ok(danhSach);
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> layThongTinHomeStay(
            @PathVariable Long id
    ) {

        try {

            HomeStayDTO dto = homeStayService.layThongTinHomeStay(
                    id
            );

            return ResponseEntity.ok(dto);

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/the-loai")
    public ResponseEntity<List<HomeStayDTO>> layHomeStayTheoTheLoai(
            @RequestParam TheLoaiHomeStay theLoai
    ) {
        return ResponseEntity.ok(
                homeStayService.layHomeStayTheoTheLoai(theLoai)
        );
    }

    @GetMapping("/tim-kiem")
    public ResponseEntity<?> timKiemHomeStay(
            @RequestParam String tinhThanh,

            @RequestParam(required = false)
            TheLoaiHomeStay loaiHomeStay,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate ngayNhanPhong,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate ngayTraPhong,

            @RequestParam
            Integer soNguoi,

            @RequestParam(defaultValue = "0") int trang,

            @RequestParam(defaultValue = "8") int kichThuoc
    ) {
        if (trang < 0 || kichThuoc < 1 || kichThuoc > 50) {
            return ResponseEntity.badRequest()
                    .body("Thông tin phân trang không hợp lệ!");
        }

        Page<HomeStayDTO> ketQua =
                homeStayService.timKiemHomeStay(
                        tinhThanh,
                        loaiHomeStay,
                        ngayNhanPhong,
                        ngayTraPhong,
                        soNguoi,
                        trang,
                        kichThuoc
                );

        return ResponseEntity.ok(ketQua);
    }

    @GetMapping("/kham-pha")
    public ResponseEntity<?> layDanhSachHomeStayKhamPha(
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "8") int kichThuoc,
            @RequestParam(required = false) String tinhThanh,
            @RequestParam(required = false) TheLoaiHomeStay loaiHinh
    ) {
        if (trang < 0 || kichThuoc < 1 || kichThuoc > 50) {
            return ResponseEntity.badRequest()
                    .body("Thông tin phân trang không hợp lệ!");
        }

        Page<HomeStayDTO> ketQua = homeStayService.layDanhSachHomeStayKhamPha(
                trang,
                kichThuoc,
                tinhThanh,
                loaiHinh
        );

        return ResponseEntity.ok(ketQua);
    }

    @GetMapping("/diem-den-noi-bat")
    public ResponseEntity<List<DiemDenNoiBatResponse>> getDiemDenNoiBat(
            @RequestParam(defaultValue = "4") int limit
    ) {
        return ResponseEntity.ok(homeStayService.getDiemDenNoiBat(limit));
    }

}
