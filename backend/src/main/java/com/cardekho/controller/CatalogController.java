package com.cardekho.controller;

import com.cardekho.entity.Brand;
import com.cardekho.entity.CarModel;
import com.cardekho.entity.City;
import com.cardekho.entity.UsedCar;
import com.cardekho.entity.Variant;
import com.cardekho.repository.BrandRepository;
import com.cardekho.repository.CarModelRepository;
import com.cardekho.repository.CityRepository;
import com.cardekho.repository.UsedCarRepository;
import com.cardekho.repository.VariantRepository;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class CatalogController {
    private final BrandRepository brandRepository;
    private final CityRepository cityRepository;
    private final CarModelRepository modelRepository;
    private final VariantRepository variantRepository;
    private final UsedCarRepository usedCarRepository;

    public CatalogController(BrandRepository brandRepository, CityRepository cityRepository,
                             CarModelRepository modelRepository, VariantRepository variantRepository,
                             UsedCarRepository usedCarRepository) {
        this.brandRepository=brandRepository;
        this.cityRepository=cityRepository;
        this.modelRepository=modelRepository;
        this.variantRepository=variantRepository;
        this.usedCarRepository=usedCarRepository;
    }

    @GetMapping("/catalog/brands")
    public List<Brand> brands(){return brandRepository.findAll(Sort.by("name")); }

    @GetMapping("/catalog/cities")
    public List<City> cities(){return cityRepository.findAll(Sort.by("name")); }

    @GetMapping("/catalog/models")
    public Page<CarModel> models(
        @RequestParam(required=false) Long brandId,
        @RequestParam(required=false) String q,
        @PageableDefault(size=12,sort="name") Pageable pageable) {
        return modelRepository.findAll((root, query, criteria) -> {
            List<Predicate> predicates=new ArrayList<>();
            if (brandId != null) predicates.add(criteria.equal(root.get("brand").get("id"),brandId));
            if (q != null && !q.isBlank()) predicates.add(criteria.like(criteria.lower(root.get("name")), "%"+q.toLowerCase()+"%"));
            return predicates.isEmpty() ? criteria.conjunction() : criteria.and(predicates.toArray(Predicate[]::new));
        }, pageable);
    }

    @GetMapping("/catalog/models/{slug}")
    public CarModel model(@PathVariable String slug){
        return modelRepository.findBySlug(slug).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Model not found"));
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
