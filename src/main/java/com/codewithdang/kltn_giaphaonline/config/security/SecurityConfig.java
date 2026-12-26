package com.codewithdang.kltn_giaphaonline.config.security;

import org.springframework.http.HttpMethod;
import com.codewithdang.kltn_giaphaonline.service.access.RolePermissionCache;
import com.codewithdang.kltn_giaphaonline.utils.ConstantUtils;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;

import static com.codewithdang.kltn_giaphaonline.config.security.SecurityWhitelist.SWAGGER_ENDPOINTS;

/**
 * Allow or block requests
 */
@Slf4j
@Configuration
@EnableWebSecurity
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@RequiredArgsConstructor
public class SecurityConfig {

    CustomJwtDecoder customJwtDecoder;
    JwtAuthEntryPoint jwtAuthEntryPoint;
    RateLimitFilter rateLimitFilter;
    CorsConfigurationSource corsConfigurationSource;
    RolePermissionCache rolePermissionCache;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity httpSecurity) throws Exception {
        httpSecurity
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .httpBasic(httpBasic -> httpBasic.disable())

                .authorizeHttpRequests(auth ->
                        auth.requestMatchers(SecurityWhitelist.PUBLIC_ENDPOINTS.toArray(String[]::new)).permitAll()
                                .requestMatchers(SWAGGER_ENDPOINTS.toArray(String[]::new)).permitAll()
                                .requestMatchers(HttpMethod.GET, SecurityWhitelist.PUBLIC_GET_ENDPOINTS.toArray(String[]::new)).permitAll()
                                .anyRequest().authenticated()
                )

                .addFilterBefore(rateLimitFilter, UsernamePasswordAuthenticationFilter.class)

                .oauth2ResourceServer(oauth ->
                        oauth.bearerTokenResolver(new CustomCookiesResolver(ConstantUtils.ACCESS_TOKEN, customJwtDecoder))
                                .jwt(jwt ->
                                        jwt.jwtAuthenticationConverter(jwtAuthenticationConverter())
                                                .decoder(customJwtDecoder)
                                )
                                .authenticationEntryPoint(jwtAuthEntryPoint)

                );

        return httpSecurity.build();
    }

    /** Đổi claim vai trò trong JWT thành authority, kèm toàn bộ quyền mà vai trò đó được định nghĩa trong enum. */
    @Bean
    public JwtAuthenticationConverter jwtAuthenticationConverter() {
        JwtAuthenticationConverter converter = new JwtAuthenticationConverter();

        converter.setJwtGrantedAuthoritiesConverter(jwt -> {
            // 1. Sử dụng converter mặc định để lấy Roles từ claim "scope"
            JwtGrantedAuthoritiesConverter defaultConverter = new JwtGrantedAuthoritiesConverter();
            defaultConverter.setAuthorityPrefix("");

            Collection<GrantedAuthority> authorities = defaultConverter.convert(jwt);

            // 2. Tạo một tập hợp mới để chứa cả Role và Permission
            Set<GrantedAuthority> totalAuthorities = new HashSet<>(authorities);

            // 3. Quyền của từng Role lấy từ CSDL (có bộ nhớ đệm)
            for (GrantedAuthority auth : authorities) {
                String roleName = auth.getAuthority();
                // Xóa prefix "ROLE_" để khớp với tên trong CSDL
                String cleanRoleName = roleName.startsWith("ROLE_")
                        ? roleName.substring(5)
                        : roleName;

                rolePermissionCache.permissionsOf(cleanRoleName)
                        .forEach(permission -> totalAuthorities.add(new SimpleGrantedAuthority(permission)));
            }

            return totalAuthorities;
        });

        return converter;
    }

}
