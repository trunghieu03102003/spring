package vn.tayjava.config;

import com.sendgrid.SendGrid;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityCustomizer;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import vn.tayjava.service.UserServiceDetail;

import static org.springframework.security.config.http.SessionCreationPolicy.STATELESS;

@Configuration // Đánh dấu đây là class cấu hình Spring, chứa các @Bean
@RequiredArgsConstructor // Lombok: tự sinh constructor cho các field final, giúp Spring inject
public class AppConfig {

    @Value("${spring.sendgrid.api-key}") // Inject giá trị API key từ file cấu hình application.properties/yml
    private String apiKey;

    private final CustomizeRequestFilter requestFilter; // Custom filter để xử lý request (logging, JWT...)
    private final UserServiceDetail userServiceDetail;  // Service load thông tin User cho Spring Security

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Tắt CSRF, phù hợp với API REST hoặc khi dùng JWT
                .csrf(AbstractHttpConfigurer::disable)

                // Cấu hình quyền truy cập
                .authorizeHttpRequests(request -> request
                        .requestMatchers("/**").permitAll() // Cho phép tất cả URL không cần login (chỗ này nếu để /** thì Security hầu như bị bypass)
                        .anyRequest().authenticated()      // Các request còn lại bắt buộc xác thực
                )

                // Session stateless -> không lưu trạng thái đăng nhập (phù hợp JWT)
                .sessionManagement(manager -> manager.sessionCreationPolicy(STATELESS))

                // Đăng ký AuthenticationProvider và thêm custom filter trước UsernamePasswordAuthenticationFilter
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(requestFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();

        // Đăng ký service load thông tin user cho Spring Security
        authProvider.setUserDetailsService(userServiceDetail.userDetailsService());
        // Cấu hình mã hóa mật khẩu (BCrypt)
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        // Lấy AuthenticationManager từ cấu hình Spring Security
        return config.getAuthenticationManager();
    }

    @Bean
    public WebSecurityCustomizer ignoreResoure() {
        // Bỏ qua security cho các đường dẫn public (Swagger, Actuator, static resources...)
        return webSecurity -> webSecurity.ignoring()
                .requestMatchers("/actuator/**", "/webjars/**", "/swagger-ui/**");
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        // Cấu hình CORS cho toàn bộ API
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")            // Áp dụng cho tất cả endpoint
                        .allowedOrigins("*")          // Cho phép tất cả domain gọi
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS"); // Các method cho phép
            }
        };
    }

    // 2 bean dưới bạn bảo bỏ qua phần giải thích
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SendGrid sendGrid(){
        return new SendGrid(apiKey);
    }
}
//                      ┌─────────────────────┐
//                      │  UserServiceDetail  │ (Từ @Service)
//                      └─────────┬───────────┘
//                                │
//                      ┌─────────▼────────────┐
//                      │authenticationProvider│
//                      └─────────▲────────────┘
//                                │
//        ┌───────────────────────┼─────────────────────┐
//        │                       │                     │
//     ┌──▼───┐             ┌─────▼─────┐         ┌─────▼─────┐
//     │PasswordEncoder()   │requestFilter│       │securityFilterChain()
//     └───────┘            (CustomizeReq)              │
//                                                      │
//                                              ┌───────▼─────────┐
//                                              │AuthenticationManager()│
//                                              └─────────────────┘
//PasswordEncoder (BCryptPasswordEncoder) — vì authenticationProvider cần nó.
//
//UserServiceDetail — vì authenticationProvider cần nó.
//
//authenticationProvider — phụ thuộc vào 2 bean trên.
//
//requestFilter (CustomizeRequestFilter) — được Spring tạo sớm để inject vào securityFilterChain.
//
//securityFilterChain(HttpSecurity) — dùng cả authenticationProvider và requestFilter.
//
//authenticationManager(AuthenticationConfiguration) — tạo khi cần inject.
//
//ignoreResoure() — cấu hình bỏ qua security cho Swagger, Actuator.
//
//corsConfigurer() — cấu hình CORS cho toàn bộ API.
//
//sendGrid() — tạo khi cần gửi email.

