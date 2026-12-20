package com.wheelo.controller;

import com.wheelo.entity.CarModel;
import com.wheelo.repository.CarModelRepository;
import com.wheelo.repository.VariantRepository;
import com.wheelo.service.CarImageResolver;
import com.wheelo.service.CarImageResolver.CarImageResolution;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/admin/car-images")
public class CarImageAuditController {
    private static final Pattern YEAR_TAG = Pattern.compile("\\[(\\d{4}(?:-\\d{4})?)\\]");

    private final CarModelRepository modelRepository;
    private final VariantRepository variantRepository;
    private final CarImageResolver imageResolver;

    public CarImageAuditController(CarModelRepository modelRepository, VariantRepository variantRepository,
                                   CarImageResolver imageResolver) {
        this.modelRepository = modelRepository;
        this.variantRepository = variantRepository;
        this.imageResolver = imageResolver;
    }

    @GetMapping("/audit")
    public ImageAudit audit() {
        Map<String, Long> counts = new LinkedHashMap<>();
        counts.put("override", 0L);
        counts.put("local", 0L);
        counts.put("api", 0L);
        counts.put("fallback", 0L);
        counts.put("silhouette", 0L);
        List<ImageAuditEntry> models = new ArrayList<>();
        List<CarModel> allModels = modelRepository.findAll();
        List<Long> modelIds = allModels.stream().map(CarModel::getId).toList();
        Map<Long, TreeSet<String>> modelYears = new LinkedHashMap<>();
        if (!modelIds.isEmpty()) {
            for (VariantRepository.VariantYearProjection variant : variantRepository.findYearTagsByModelIds(modelIds)) {
                Matcher matcher = YEAR_TAG.matcher(variant.getVariantName());
                while (matcher.find()) {
                    modelYears.computeIfAbsent(variant.getModelId(), ignored -> new TreeSet<>())
                        .add(matcher.group(1));
                }
            }
        }

        for (CarModel model : allModels) {
            CarImageResolution image = imageResolver.resolve(model);
            counts.compute(image.imageSource(), (source, count) -> count == null ? 1L : count + 1);
            models.add(new ImageAuditEntry(
                model.getBrand().getName(), model.getName(), image.bodyType(),
                years(model, modelYears.get(model.getId())),
                image.imageSource(), image.imageUrl(), image.reason()
            ));
        }

        long noImageCount = models.stream().filter(model -> model.imageUrl() == null || model.imageUrl().isBlank()).count();
        return new ImageAudit(models.size(), noImageCount, counts, models);
    }

    @GetMapping(value="/missing.csv", produces="text/csv")
    public ResponseEntity<String> missingRealImagesCsv() {
        StringBuilder csv = new StringBuilder("make,model,body_type,years,reason\r\n");
        for (ImageAuditEntry model : audit().models()) {
            if (!"fallback".equals(model.imageSource()) && !"silhouette".equals(model.imageSource())) {
                continue;
            }
            csv.append(csv(model.make())).append(',')
                .append(csv(model.model())).append(',')
                .append(csv(model.bodyType())).append(',')
                .append(csv(model.years())).append(',')
                .append(csv(model.reason())).append("\r\n");
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"missing_real_images.csv\"")
            .contentType(new MediaType("text", "csv"))
            .body(csv.toString());
    }

    private String years(CarModel model, TreeSet<String> years) {
        if (years == null) years = new TreeSet<>();
        if (years.isEmpty() && model.getLaunchYear() != null) {
            years.add(model.getLaunchYear().toString());
        }
        return String.join("|", years);
    }

    private static String csv(String value) {
        String safe = value == null ? "" : value;
        return "\"" + safe.replace("\"", "\"\"") + "\"";
    }

    public record ImageAudit(int modelCount, long modelsWithoutImage, Map<String, Long> counts,
                             List<ImageAuditEntry> models) {}

    public record ImageAuditEntry(String make, String model, String bodyType, String years,
                                  String imageSource, String imageUrl, String reason) {}
}
