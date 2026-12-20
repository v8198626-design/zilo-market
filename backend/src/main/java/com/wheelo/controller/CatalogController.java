package com.wheelo.controller;

import com.wheelo.entity.Brand;
import com.wheelo.entity.CarModel;
import com.wheelo.entity.City;
import com.wheelo.entity.UsedCar;
import com.wheelo.entity.Variant;
import com.wheelo.repository.BrandRepository;
import com.wheelo.repository.CarModelRepository;
import com.wheelo.repository.CityRepository;
import com.wheelo.repository.UsedCarRepository;
import com.wheelo.repository.VariantRepository;
import com.wheelo.service.CarImageResolver;
import com.wheelo.service.CarImageResolver.CarImageResolution;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.Set;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final BrandRepository brandRepository;
    private final CityRepository cityRepository;
    private final CarModelRepository modelRepository;
    private final VariantRepository variantRepository;
    private final UsedCarRepository usedCarRepository;
    private final CarImageResolver carImageResolver;

    public CatalogController(BrandRepository brandRepository, CityRepository cityRepository,
                             CarModelRepository modelRepository, VariantRepository variantRepository,
                             UsedCarRepository usedCarRepository, CarImageResolver carImageResolver) {
        this.brandRepository=brandRepository;
        this.cityRepository=cityRepository;
        this.modelRepository=modelRepository;
        this.variantRepository=variantRepository;
        this.usedCarRepository=usedCarRepository;
        this.carImageResolver=carImageResolver;
    }

    @GetMapping("/catalog/brands")
    public List<Brand> brands(){return brandRepository.findAll(Sort.by("name")); }

    @GetMapping("/catalog/cities")
    public List<City> cities(){return cityRepository.findAll(Sort.by("name")); }

    @GetMapping("/catalog/models")
    public Page<CarModelResponse> models(
        @RequestParam(required=false) Long brandId,
        @RequestParam(required=false) String q,
        @PageableDefault(size=12,sort="name") Pageable pageable) {
        return modelRepository.findAll((root, query, criteria) -> {
            List<Predicate> predicates=new ArrayList<>();
            if (brandId != null) predicates.add(criteria.equal(root.get("brand").get("id"),brandId));
            if (q != null && !q.isBlank()) predicates.add(criteria.like(criteria.lower(root.get("name")), "%"+q.toLowerCase()+"%"));
            return predicates.isEmpty() ? criteria.conjunction() : criteria.and(predicates.toArray(Predicate[]::new));
        }, pageable).map(this::modelResponse);
    }

    @GetMapping("/catalog/models/{slug}")
    public CarModelResponse model(@PathVariable String slug){
        return modelResponse(findModel(slug));
    }

    @GetMapping("/catalog/models/{slug}/image")
    public CarImageResolution modelImage(
        @PathVariable String slug,
        @RequestParam(required=false) List<String> exclude,
        @RequestParam(required=false) String variant
    ) {
        return carImageResolver.resolve(findModel(slug),
            exclude == null ? Set.of() : new LinkedHashSet<>(exclude), variant);
    }

    @GetMapping("/catalog/models/{slug}/variants")
    public List<Variant> modelVariants(@PathVariable String slug){
        CarModel model=modelRepository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Model not found"));
        return variantRepository.findByModelId(model.getId());
    }

    @GetMapping("/catalog/variants/{id}")
    public Variant variant(@PathVariable Long id){
        return variantRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Variant not found"));
    }

    private CarModel findModel(String slug) {
        return modelRepository.findBySlug(slug)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Model not found"));
    }

    private CarModelResponse modelResponse(CarModel model) {
        CarImageResolution image = carImageResolver.resolve(model);
        return new CarModelResponse(
            model.getId(), model.getBrand(), model.getName(), model.getSlug(), model.getBodyType(),
            model.getLaunchYear(), model.getImageStatus(), model.getCategory(), model.getIsElectric(),
            model.getIndicativeStartPrice(), model.getPriceIsApprox(), model.getPriceNote(),
            image.imageUrl(), image.imageSource(), image.attribution(), image.licenseUrl(), image.reason()
        );
    }

    public record CarModelResponse(
        Long id,
        Brand brand,
        String name,
        String slug,
        String bodyType,
        Integer launchYear,
        String imageStatus,
        String category,
        Boolean isElectric,
        Long indicativeStartPrice,
        Boolean priceIsApprox,
        String priceNote,
        String imageUrl,
        String imageSource,
        String imageAttribution,
        String imageLicenseUrl,
        String imageReason
    ) {}

    @PostMapping("/compare")
    public List<Variant> compare(@RequestBody List<Long> ids){
        if(ids == null || ids.isEmpty()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Select at least one variant");
        if(ids.size()>4) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Compare at most four variants");
        return variantRepository.findAllById(ids);
    }

    @GetMapping("/used-cars")
    public Page<UsedCar> usedCars(
        @RequestParam(required=false) String city,
        @RequestParam(required=false) String brand,
        @RequestParam(required=false) String fuel,
        @RequestParam(required=false) String transmission,
        @RequestParam(required=false) Integer year,
        @RequestParam(required=false) Long minPrice,
        @RequestParam(required=false) Long maxPrice,
        @RequestParam(required=false) String q,
        @PageableDefault(size=12,sort="createdAt") Pageable pageable) {
        return usedCarRepository.findAll((root, query, criteria) -> {
            List<Predicate> predicates=new ArrayList<>();
            predicates.add(criteria.equal(root.get("status"),"ACTIVE"));
            if(city!=null&&!city.isBlank()) predicates.add(criteria.equal(root.get("city"),city));
            if(brand!=null&&!brand.isBlank()) predicates.add(criteria.equal(root.get("brand"),brand));
            if(fuel!=null&&!fuel.isBlank()) predicates.add(criteria.equal(root.get("fuelType"),fuel));
            if(transmission!=null&&!transmission.isBlank()) predicates.add(criteria.equal(root.get("transmission"),transmission));
            if(year!=null) predicates.add(criteria.equal(root.get("manufactureYear"),year));
            if(minPrice!=null) predicates.add(criteria.greaterThanOrEqualTo(root.get("price"),minPrice));
            if(maxPrice!=null) predicates.add(criteria.lessThanOrEqualTo(root.get("price"),maxPrice));
            if(q!=null&&!q.isBlank()) predicates.add(criteria.like(criteria.lower(root.get("title")), "%"+q.toLowerCase()+"%"));
            return criteria.and(predicates.toArray(Predicate[]::new));
        }, pageable);
    }

    @GetMapping("/used-cars/{slug}")
    public UsedCar usedCar(@PathVariable String slug){
        return usedCarRepository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Used car not found"));
    }
}
