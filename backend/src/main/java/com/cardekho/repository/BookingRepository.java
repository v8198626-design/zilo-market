package com.cardekho.repository;
import com.cardekho.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface BookingRepository extends JpaRepository<Booking,Long> {
 List<Booking> findByDealerId(Long dealerId);
}
