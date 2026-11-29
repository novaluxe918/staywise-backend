package com.hoainhi.staywise.controllers;

import com.hoainhi.staywise.dtos.GiaPhongDTO;
import com.hoainhi.staywise.services.serviceimpl.GiaPhongServiceImpl;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/giaPhong")
public class GiaPhongController {

    @Autowired
    private GiaPhongServiceImpl giaPhongService;

    @GetMapping("/show-all")
    public ResponseEntity<Page<GiaPhongDTO>> showAllGiaPhong(
            @RequestParam(defaultValue = "") String tuKhoa,
            @RequestParam(defaultValue = "0") int trang,
            @RequestParam(defaultValue = "5") int kichThuoc,
            @RequestParam Long maHomeStay
    ) {
        return ResponseEntity.ok(
                giaPhongService.showAllGiaPhong(
                        tuKhoa,
                        trang,
                        kichThuoc,
                        maHomeStay
                )
        );
    }

    @PostMapping(value = "/save", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> themGiaPhong(@ModelAttribute GiaPhongDTO giaPhongDTO){
        try{
            String message = giaPhongService.saveGiaPhong(giaPhongDTO);
             return ResponseEntity.ok(message);
        } catch (ConstraintViolationException e) {
            return ResponseEntity.badRequest().body(e.getMessage());

        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @DeleteMapping("/xoa/{id}")
    public ResponseEntity<String> xoa(@PathVariable Long id) {
        giaPhongService.xoa(id);
        return ResponseEntity.ok("Xóa giá phòng thành công");
    }

    @GetMapping("/phong/{maPhong}")
    public ResponseEntity<List<GiaPhongDTO>> getGiaPhognByMaPhong(        @PathVariable Long maPhong
    ){
      return ResponseEntity.ok( giaPhongService.getGiaPhongByMaPhong(maPhong));
    }

    @PostMapping("/ket-qua-ai")
    public ResponseEntity<?> getDuLieuAI(@ModelAttribute GiaPhongDTO giaPhongDTO) {
        try {
            // 1. Hứng chuỗi JSON trả về từ service
            String ketQuaJson = giaPhongService.getDuLieuAI(giaPhongDTO);

            // 2. Chuyển chuỗi String thành đối tượng JSON (JsonNode) để trả về đúng định dạng object
            ObjectMapper objectMapper = new ObjectMapper();
            JsonNode jsonNode = objectMapper.readTree(ketQuaJson);

            return ResponseEntity.ok(jsonNode);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("message", "Lỗi khi phân tích giá AI: " + e.getMessage()));
        }
    }

}
