package com.wheelo.repository;
import com.wheelo.entity.CarModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import java.util.List;
import java.util.Optional;
public interface CarModelRepository extends JpaRepository<CarModel,Long>, JpaSpecificationExecutor<CarModel> {
    Optional<CarModel> findBySlug(String slug);
    List<CarModel> findByBrandId(Long brandId);
    List<CarModel> findByBrandIdAndBodyTypeAndIdNotOrderByName(Long brandId, String bodyType, Long id);
}
