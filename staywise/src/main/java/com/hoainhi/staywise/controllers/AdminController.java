package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.CapNhatTrangThaiXacMinhDTO;
import com.hoainhi.staywise.dtos.ThongKeAdminDTO;
import com.hoainhi.staywise.enums.VaiTro;
import com.hoainhi.staywise.dtos.NguoiDungResponseDTO;
import com.hoainhi.staywise.dtos.TuChoiHomeStayDTO;
import com.hoainhi.staywise.services.serviceimpl.HomeStayServiceImpl;
import com.hoainhi.staywise.services.serviceimpl.KhuyenMaiPhongServiceImpl;
import com.hoainhi.staywise.services.serviceimpl.NguoiDungServiceImpl;
import com.hoainhi.staywise.services.serviceimpl.ThongKeAdminServiceImpl;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.AccessDeniedException;
import java.security.Principal;
import java.time.Year;
import java.util.Map;


@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private HomeStayServiceImpl homeStayService;

    @Autowired
    private NguoiDungServiceImpl nguoiDungService;

    @Autowired
    private KhuyenMaiPhongServiceImpl khuyenMaiPhongService;

    @Autowired
    private ThongKeAdminServiceImpl thongKeAdminService;



    @PutMapping("/duyet/{id}")
    public ResponseEntity<?> duyetHomeStay(@PathVariable Long id){
        try{
            homeStayService.duyetHomeStay(id);
            return ResponseEntity.ok().body("Da duyet homestay");

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @PutMapping("/tuChoi/{id}")
    public ResponseEntity<?> tuChoiHomeStay(
            @PathVariable Long id,
            @RequestBody TuChoiHomeStayDTO dto
    ) {
        try {
            homeStayService.tuChoiHomeStay(
                    id,
                    dto.getLyDoTuChoi()
            );

            return ResponseEntity.ok("Đã từ chối HomeStay");

        } catch (Exception e) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(e.getMessage());
        }
    }

    @DeleteMapping("/xoa/{id}")
    public ResponseEntity<?> xoaHomeStay(@PathVariable Long id){
        try{
            homeStayService.xoa(id);
            return ResponseEntity.ok().body("Da xoa thanh cong!");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }

    @GetMapping("/danhSachOwner")
    public ResponseEntity<Page<NguoiDungResponseDTO>> getDanhSachOwner(

            @RequestParam(defaultValue = "") String tuKhoa,

            @RequestParam(defaultValue = "0") int trang,

            @RequestParam(defaultValue = "5") int kichThuoc

    ) {

        return ResponseEntity.ok(
                nguoiDungService.getDanhSachOwner(
                        tuKhoa,
                        trang,
                        kichThuoc
                )
        );
    }

    @PutMapping("/capNhatTrangThaiXacMinh/{maNguoiDung}")
    public ResponseEntity<String> capNhatTrangThaiXacMinh(
            @PathVariable Long maNguoiDung,
            @Valid @RequestBody CapNhatTrangThaiXacMinhDTO dto) {

        nguoiDungService.capNhatTrangThaiXacMinh(maNguoiDung, dto);

        return ResponseEntity.ok("Cập nhật trạng thái xác minh thành công");
    }

    @PatchMapping("/ngung-kinh-doanh/{id}")
    public ResponseEntity<?> ngungKinhDoanh(@PathVariable Long id) {
        homeStayService.ngungKinhDoanh(id);

        return ResponseEntity.ok(
                "Đã tạm ngưng kinh doanh HomeStay"
        );
    }

    @GetMapping("/danh-sach")
    public ResponseEntity<?> getAllKhuyenMai(Pageable pageable) {
        return ResponseEntity.ok(
                khuyenMaiPhongService.getAllKhuyenMai(pageable)
        );
    }

    @PutMapping("/khoa/{id}")
    public ResponseEntity<?> khoaKhuyenMai(
            @PathVariable Long id,
            @RequestParam String lyDo
    ) {
        return ResponseEntity.ok(
                khuyenMaiPhongService.khoaKhuyenMai(id, lyDo)
        );
    }

    @PutMapping("/mo-khoa/{id}")
    public ResponseEntity<?> moKhoaKhuyenMai(@PathVariable Long id) {
        return ResponseEntity.ok(
                khuyenMaiPhongService.moKhoaKhuyenMai(id)
        );
    }

    @PutMapping("/vai-tro/{id}")
    public ResponseEntity<?> doiVaiTro(
            @PathVariable Long id,
            @RequestParam VaiTro vaiTroMoi,
            Principal principal
    ) throws AccessDeniedException {
        nguoiDungService.capNhatVaiTro(id, vaiTroMoi, principal.getName());
        return ResponseEntity.ok("Cập nhật vai trò thành công");
    }

    @GetMapping("/thong-ke")
    public ResponseEntity<ThongKeAdminDTO> getThongKe(
            @RequestParam(required = false) Integer nam) {
        int namTruyVan = (nam != null) ? nam : Year.now().getValue();
        return ResponseEntity.ok(thongKeAdminService.getThongKeAdmin(namTruyVan));
    }

    @GetMapping("/ai-phan-tich")
    public ResponseEntity<?> phanTichBangAI(
            @RequestParam(required = false) Integer nam) {
        int namTruyVan = (nam != null) ? nam : Year.now().getValue();
        String ketQua = thongKeAdminService.phanTichThongKeBangAI(namTruyVan);
        return ResponseEntity.ok(Map.of("noiDung", ketQua));
    }

}
