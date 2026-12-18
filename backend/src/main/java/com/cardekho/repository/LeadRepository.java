package com.cardekho.repository;
import com.cardekho.entity.Lead;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface LeadRepository extends JpaRepository<Lead,Long> {
 List<Lead> findByDealerId(Long dealerId);
}
