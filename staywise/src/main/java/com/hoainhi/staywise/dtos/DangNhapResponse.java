package com.hoainhi.staywise.dtos;


public record DangNhapResponse(
        String token,
        Long id,
        String email,
        String vaiTro,
        String hoTen,
        String anhDaiDien,
        String trangThaiXacMinh,
        String lyDoTuChoiXacMinh
) {}