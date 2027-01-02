package com.hoainhi.staywise.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class BieuDoThangDTO {
    private int thang;
    private long soUser;
    private long soOwner;
    private long soAdmin;
}
