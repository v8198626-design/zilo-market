package com.cardekho.repository;

import com.cardekho.entity.DealerProfile;
import com.cardekho.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface DealerProfileRepository extends JpaRepository<DealerProfile, Long> {
    Optional<DealerProfile> findByUser(User user);
}
