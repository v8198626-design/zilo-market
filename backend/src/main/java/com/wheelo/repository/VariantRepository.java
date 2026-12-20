package com.wheelo.repository;
import com.wheelo.entity.Variant;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface VariantRepository extends JpaRepository<Variant,Long> {
    Optional<Variant> findBySlug(String slug);
    List<Variant> findByModelId(Long modelId);

    @Query("select v.model.id as modelId, v.name as variantName from Variant v where v.model.id in :modelIds")
    List<VariantYearProjection> findYearTagsByModelIds(@Param("modelIds") List<Long> modelIds);

    interface VariantYearProjection {
        Long getModelId();
        String getVariantName();
    }
}
