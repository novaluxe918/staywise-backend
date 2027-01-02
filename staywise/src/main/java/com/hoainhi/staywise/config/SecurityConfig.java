
package com.hoainhi.staywise.config;

import com.hoainhi.staywise.security.*;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2SuccessHandler oAuth2SuccessHandler;
    private final OAuth2FailureHandler oAuth2FailureHandler;
    private final CustomAuthorizationRequestResolver authorizationRequestResolver;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            CustomOAuth2UserService customOAuth2UserService,
            OAuth2SuccessHandler oAuth2SuccessHandler,
            OAuth2FailureHandler oAuth2FailureHandler,
             CustomAuthorizationRequestResolver authorizationRequestResolver
    ) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.customOAuth2UserService = customOAuth2UserService;
        this.oAuth2SuccessHandler = oAuth2SuccessHandler;
        this.oAuth2FailureHandler = oAuth2FailureHandler;
        this.authorizationRequestResolver = authorizationRequestResolver;
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration config = new CorsConfiguration();

        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
        );
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", config);

        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http
    ) throws Exception {

        http
                .cors(cors ->
                        cors.configurationSource(corsConfigurationSource())
                )

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.IF_REQUIRED
                        )
                )

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        .requestMatchers(HttpMethod.POST, "/thanh-toan/payos-webhook").permitAll()
                        .requestMatchers("/auth/**", "/oauth2/**", "/login/oauth2/**").permitAll()
                        .requestMatchers(HttpMethod.GET, "/nguoidung/show-all").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/nguoidung/trang-thai/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/homestay/timKiem").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/dichVu/save").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/dichVu/xoa/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/tienich/save").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/tienich/xoa/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/giuong/save").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/giuong/xoa/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/theloaitienich/save").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/theloaitienich/xoa/**").hasRole("ADMIN")
                        .requestMatchers("/owner/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/homestay/save").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/homestay/da-duyet").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/phong/timKiem").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/phong/save").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/phong/xoa/**").hasRole("OWNER")
                        .requestMatchers("/giaPhong/**", "/gia-phong/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.POST, "/khuyen-mai/save").hasRole("OWNER")
                        .requestMatchers(HttpMethod.DELETE, "/khuyen-mai/xoa/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/khuyen-mai/homestay/**").hasAnyRole("OWNER", "ADMIN")
                        .requestMatchers(HttpMethod.GET, "/dat-phong/show-all").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PATCH, "/dat-phong/xac-nhan/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.PUT, "/dat-phong/hoan-tat/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/dat-phong/homestay/**").hasAnyRole("OWNER", "ADMIN")
                        .requestMatchers("/danh-gia/chu-home-stay/**").hasRole("OWNER")
                        .requestMatchers(HttpMethod.GET, "/danh-gia").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/danh-gia/an/**", "/danh-gia/hien-thi/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/danh-gia/dat-phong/**").authenticated()

                        .requestMatchers("/dat-phong/**").authenticated()


                        .requestMatchers(HttpMethod.GET,
                                "/homestay/**",
                                "/phong/**",
                                "/khuyen-mai/homestay-uu-dai/**",
                                "/danh-gia/homestay/**"
                        ).permitAll()

                        .requestMatchers(
                                "/api/ai/chat",
                                "/homestay/diem-den-noi-bat",
                                "/api/ai/tu-van",
                                "/hanh-chinh/**",
                                "/tienich/timKiem",
                                "/dichVu/timKiem"
                        ).permitAll()

                        .requestMatchers("/thong-bao/**").authenticated()

                        .anyRequest().authenticated()
                )


                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(endpoint ->
                                endpoint.authorizationRequestResolver(
                                        authorizationRequestResolver
                                )
                        )
                        .userInfoEndpoint(userInfo ->
                                userInfo.oidcUserService(customOAuth2UserService)
                        )
                        .successHandler(oAuth2SuccessHandler)
                        .failureHandler(oAuth2FailureHandler)
                )
                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}
