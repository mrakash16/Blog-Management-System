package com.blog.management.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.cache.CacheManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.blog.management.entity.Role;
import com.blog.management.entity.User;
import com.blog.management.repository.UserRepository;

@Configuration
public class DataInitializer {

    @Bean
    CommandLineRunner initAdminUser(UserRepository userRepository, PasswordEncoder passwordEncoder){

        return args->{
            if(userRepository.findByEmail("admin@blog.com").isEmpty()){
                User admin = new User();
                admin.setUsername("admin");
                admin.setEmail("admin@blog.com");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setRole(Role.ROLE_ADMIN);
                userRepository.save(admin);
            }
        };
    }

    @Bean
    CommandLineRunner clearCachesOnStartup(CacheManager cacheManager) {
        return args -> {
            if (cacheManager.getCache("posts") != null) {
                cacheManager.getCache("posts").clear();
                System.out.println("Cleared 'posts' cache on startup to avoid stale entries.");
            }
        };
    }
    
}
