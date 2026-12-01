package com.exam;

import com.exam.model.Category;
import com.exam.model.User;
import com.exam.repo.CategoryRepository;
import com.exam.repo.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class ExamApplication {
    public static void main(String[] args) { SpringApplication.run(ExamApplication.class, args); }

    /** Creates a default admin on first run. */
    @Bean CommandLineRunner seed(UserRepository users, PasswordEncoder enc, CategoryRepository cats) {
        return a -> {
            if (cats.findByNameIgnoreCase("General").isEmpty()) { Category c = new Category(); c.setName("General"); cats.save(c); }
            if (users.findByEmail("admin@exam.com").isEmpty()) {
                User u = new User();
                u.setName("Admin"); u.setEmail("admin@exam.com");
                u.setPassword(enc.encode("admin123")); u.setRole("ADMIN");
                users.save(u);
            }
        };
    }
}
