package com.hoainhi.staywise.dtos;

import com.hoainhi.staywise.enums.TheLoaiHomeStay;
import com.hoainhi.staywise.enums.TrangThaiHomeStay;
import com.hoainhi.staywise.validations.ThemMoi;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Data
public class HomeStayDTO {
    private Long id;
    private Long maChuHomeStay;

    @NotBlank(
            message = "Tên HomeStay không được để trống",
            groups = ThemMoi.class
    )
    @Size(min = 3, max = 100, message = "Tên HomeStay phải từ 3 đến 100 ký tự")
    private String tenHomeStay;

    private String tenChuHomeStay;

    private String moTa;

    @NotBlank(message = "Phường/Xã không được để trống", groups = ThemMoi.class)
    private String phuongXa;


    @NotBlank(message = "Tỉnh/Thành phố không được để trống", groups = ThemMoi.class)
    private String tinhThanh;

    @NotBlank(message = "Địa chỉ không được để trống", groups = ThemMoi.class)
    private String diaChi;

    @NotBlank(message = "Số điện thoại không được để trống", groups = ThemMoi.class)
    @Pattern(
            regexp = "^(0[0-9]{9})$",
            message = "Số điện thoại phải gồm 10 chữ số và bắt đầu bằng 0"
    )
    private String soDienThoai;

    @NotBlank(message = "Email không được để trống", groups = ThemMoi.class)
    @Email(message = "Email không đúng định dạng")
    @Size(max = 100, message = "Email tối đa 100 ký tự")
    private String email;

    private TheLoaiHomeStay theLoaiHomeStay;

    private LocalDate ngayDangKy;

    private TrangThaiHomeStay trangThaiHomeStay;

    private String tenTheLoaiHomeStay;

    private BigDecimal giaThapNhat;

    private List<Long> danhSachTienIchHS = new ArrayList<>();
    private List<Long> danhSachDichVuHS = new ArrayList<>();

    private List<String> tienIchHienThi = new ArrayList<>();

    private List<String> dichVuHienThi = new ArrayList<>();
    private List<HinhAnhHomeStayDTO> danhSachHinhAnh = new ArrayList<>();
    private Boolean capNhatTienIchHS = false;
    private Boolean capNhatDichVuHS = false;
    private BigDecimal giaGoc;
    private BigDecimal phanTramTietKiem;
}
