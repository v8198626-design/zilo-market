package com.cardekho.repository;
import com.cardekho.entity.UsedCar;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.Optional;
public interface UsedCarRepository extends JpaRepository<UsedCar,Long>, JpaSpecificationExecutor<UsedCar> {
    Optional<UsedCar> findBySlug(String slug);
}
