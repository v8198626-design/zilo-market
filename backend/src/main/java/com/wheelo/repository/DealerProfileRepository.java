package com.wheelo.repository;

import com.wheelo.entity.DealerProfile;
import com.wheelo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DealerProfileRepository extends JpaRepository<DealerProfile, Long> {
    Optional<DealerProfile> findByUser(User user);
}
