package com.cardekho.repository;
import com.cardekho.entity.TestDrive;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface TestDriveRepository extends JpaRepository<TestDrive,Long> {
 List<TestDrive> findByDealerId(Long dealerId);
}
