package com.cardekho.config;

import com.cardekho.entity.DealerProfile;
import com.cardekho.entity.Role;
import com.cardekho.entity.User;
import com.cardekho.repository.DealerProfileRepository;
import com.cardekho.repository.RoleRepository;
import com.cardekho.repository.UserRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Component
public class DataSeeder implements ApplicationRunner {
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final DealerProfileRepository dealerProfileRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(RoleRepository roleRepository, UserRepository userRepository,
                      DealerProfileRepository dealerProfileRepository, PasswordEncoder passwordEncoder) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.dealerProfileRepository = dealerProfileRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        Role userRole = roleRepository.findByName("USER").orElseGet(() -> roleRepository.save(new Role("USER")));
        Role dealerRole = roleRepository.findByName("DEALER").orElseGet(() -> roleRepository.save(new Role("DEALER")));
        Role adminRole = roleRepository.findByName("ADMIN").orElseGet(() -> roleRepository.save(new Role("ADMIN")));

        seedUser("Aarav Shah", "user@cardekho.local", "9810000001", "USER", userRole);
        seedUser("Dealer Demo", "dealer@cardekho.local", "9810000002", "DEALER", dealerRole);
        seedUser("Admin Demo", "admin@cardekho.local", "9810000003", "ADMIN", adminRole);

        User dealer = userRepository.findByEmailIgnoreCase("dealer@cardekho.local").orElseThrow();
        if (dealerProfileRepository.findByUser(dealer).isEmpty()) {
            DealerProfile profile = new DealerProfile();
            profile.setUser(dealer);
            profile.setBusinessName("Prime Auto Hub");
            profile.setRegistrationNumber("CD-DEMO-001");
            profile.setCity("Mumbai");
            profile.setAddress("Andheri East, Mumbai");
            profile.setApproved(true);
            dealerProfileRepository.save(profile);
        }
    }

    private void seedUser(String name, String email, String phone, String roleName, Role role) {
        if (userRepository.existsByEmailIgnoreCase(email)) {
            return;
        }
        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode("Password123!"));
        user.setRoles(Set.of(role));
        userRepository.save(user);
    }
}
