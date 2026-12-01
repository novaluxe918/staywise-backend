package com.hoainhi.staywise.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.LocalTime;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "staywise.booking")
public class CauHinhDatPhong {

    private LocalTime gioNhanPhong = LocalTime.of(14, 0);

    private LocalTime gioTraPhong = LocalTime.of(12, 0);
}
