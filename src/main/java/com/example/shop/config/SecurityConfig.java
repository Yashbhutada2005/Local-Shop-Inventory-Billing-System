package com.example.shop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(requests -> requests
                .requestMatchers("/css/**", "/js/**", "/login", "/error").permitAll()
                .requestMatchers("/admin/**", "/products/new", "/products/*/edit").hasRole("ADMIN")
                .requestMatchers(org.springframework.http.HttpMethod.POST,"/products", "/products/**", "/sales/*/returns").hasRole("ADMIN")
                .anyRequest().authenticated())
                .formLogin(form -> form.loginPage("/login").defaultSuccessUrl("/", true).permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/login?logout").permitAll())
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    UserDetailsService userDetailsService(PasswordEncoder encoder,
            @Value("${shop.admin.username}") String username,
            @Value("${shop.admin.password}") String password,
            com.example.shop.repository.EmployeeRepository employees) {
        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Set SHOP_ADMIN_PASSWORD to at least 8 characters before starting the app.");
        }
        var owner=User.withUsername(username).password(encoder.encode(password)).roles("ADMIN").build();
        return name -> {
            if(name.equals(username)) return owner;
            var employee=employees.findByUsernameIgnoreCase(name).orElseThrow(() -> new org.springframework.security.core.userdetails.UsernameNotFoundException("Unknown user"));
            return User.withUsername(employee.getUsername()).password(employee.getPasswordHash()).roles("CASHIER").disabled(!employee.getActive()).build();
        };
    }
}
