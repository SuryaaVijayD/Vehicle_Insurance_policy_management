    package com.example.demo.config;

    import com.example.demo.service.CustomUserDetailService;
    import org.springframework.beans.factory.annotation.Autowired;
    import org.springframework.context.annotation.Bean;
    import org.springframework.context.annotation.Configuration;
    import org.springframework.security.authentication.AuthenticationManager;
    import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
    import org.springframework.security.config.Customizer;
    import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
    import org.springframework.security.config.annotation.web.builders.HttpSecurity;
    import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
    import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
    import org.springframework.security.config.http.SessionCreationPolicy;
    import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
    import org.springframework.security.web.SecurityFilterChain;

    @Configuration
    @EnableWebSecurity
    public class SecurityConfig {

        @Autowired
        private CustomUserDetailService customUserDetailService;

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
            return http
                    .authorizeHttpRequests(auth -> auth
                            .requestMatchers("/signin", "/signup").anonymous()
                            .requestMatchers("/static/**", "/css/**", "/js/**", "/images/**").permitAll()
                            .requestMatchers("/all-users").hasRole("ADMIN")
                            .requestMatchers("/policy/add").hasRole("ADMIN")
                            .anyRequest().authenticated()
                    )
                    .formLogin(login -> login
                            .defaultSuccessUrl("/", true)
                            .loginPage("/signin")
                            .loginProcessingUrl("/process-login")
                            .failureUrl("/signin?error")
                            .permitAll()
                    )
                    .logout(logout -> logout
                            .logoutUrl("/logout")
                            .logoutSuccessUrl("/login")
                            .permitAll()
                    )
                    .httpBasic(Customizer.withDefaults())
                    .authenticationProvider(authenticationProvider())
//                    .csrf(csrf->csrf.disable())
                    .sessionManagement(ses->ses.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                    .build();
        }

        @Bean
        public BCryptPasswordEncoder bcryptPasswordEncoder() {
            return new BCryptPasswordEncoder();
        }

        @Bean
        public DaoAuthenticationProvider authenticationProvider() {
            DaoAuthenticationProvider provider = new DaoAuthenticationProvider();
            provider.setUserDetailsService(customUserDetailService);
            provider.setPasswordEncoder(bcryptPasswordEncoder());
            return provider;
        }

        @Bean
        public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
            return authenticationConfiguration.getAuthenticationManager();
        }


    }


