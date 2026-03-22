package com.example.lab2.config;

import com.example.lab2.service.DaoUserDetailsManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;

@Configuration
@EnableWebSecurity
@Service
public class SecurityConfig {
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }
    //--------------    Cho bài 1 dùng InMemoryUserDetailsManager   ---------
//    @Bean
//    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
//        String password = passwordEncoder.encode("123");
//        UserDetails user = User.withUsername("user@gmail.com").password(password).roles("USER").build();
//        UserDetails admin = User.withUsername("admin@gmail.com").password(password).roles("ADMIN").build();
//        UserDetails user3 = User.withUsername("both@gmail.com").password(password).roles("USER","ADMIN").build();
//        return new InMemoryUserDetailsManager(user, admin, user3);
//    }

    //  --------------   Cho bài 2 dùng CSDL JDBC   -------
//    @Bean
//    public UserDetailsService userDetailsService(DataSource dataSource) {
//        return new JdbcUserDetailsManager(dataSource);
//    }

    //  ------------- Cho bài 3 dùng DaoUserDetailsManager(); thay vì JdbcUserDetailsManager
//    @Bean
//    public UserDetailsService userDetailsService() {
//        // ✅ Spring sẽ tự inject UserDAO vào đây
//        return new com.example.lab2.service.DaoUserDetailsManager();
//    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        //Bỏ cấu hình mặc định CSRF và CROS
        http.csrf(config ->config.disable()).cors(config -> config.disable());
        //Phân quyền sử dụng
        http.authorizeHttpRequests(config -> {
            config.requestMatchers("/poly/url1").authenticated();
            config.requestMatchers("/poly/url2").hasRole("USER");
            config.requestMatchers("/poly/url3").hasRole("ADMIN");
            config.requestMatchers("/poly/url4").hasAnyRole("USER","ADMIN");
            config.anyRequest().permitAll();
        });

        //Form đăng nhập mặc định
        //http.formLogin(config ->config.permitAll());
        //Ghi nhớ tài khoản
        //http.rememberMe(config->{config.tokenValiditySeconds(3*24*60*60);});
        //Đăng xuất
        //http.logout(Customizer.withDefaults());


        //Dành cho bài 3
        //Form đăng nhập
        http.formLogin(config ->{
            config.loginPage("/login/form");
            config.loginProcessingUrl("/login/check");
            config.usernameParameter("username");
            config.passwordParameter("password");
            config.defaultSuccessUrl("/",false); // mặc định theo đề là /login/succes khi đăng nhập thành công nhưng đã thay thành "/" để trở về trang chủ cho chuẩn logic web
            config.failureUrl("/login/failure");
            config.permitAll();
        });
        //Ghi nhớ tài khoản
        http.rememberMe(config->{
            config.tokenValiditySeconds(3*24*60*60);
            config.rememberMeParameter("remember-me");
            config.rememberMeCookieName("rememberMe");
        });

        //Đăng xuất
        http.logout(config ->{
            config.logoutUrl("/logout");
            config.logoutSuccessUrl("/login/exit");
            config.clearAuthentication(true);
            config.invalidateHttpSession(true);
            config.deleteCookies("remember-me");
        });
        //Xử lý từ chối truy xuất
        http.exceptionHandling(config ->config.accessDeniedPage("/access-denied"));
        return http.build();
    }
}
