package com.wheelo.service;

import com.wheelo.entity.CarModel;
import com.wheelo.repository.CarModelRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class CarImageResolver {
    private static final Logger log = LoggerFactory.getLogger(CarImageResolver.class);

    private final CarModelRepository modelRepository;
    private final ResourceLoader resourceLoader;
    private final RestClient restClient;
    private final String imageApiUrl;
    private final String imageApiKey;
    private final Map<ApiQuery, Optional<ApiImage>> apiCache = new ConcurrentHashMap<>();

    public CarImageResolver(
        CarModelRepository modelRepository,
        ResourceLoader resourceLoader,
        @Value("${app.car-images.api-url:}") String imageApiUrl,
        @Value("${app.car-images.api-key:}") String imageApiKey
    ) {
        this.modelRepository = modelRepository;
        this.resourceLoader = resourceLoader;
        this.imageApiUrl = imageApiUrl.trim();
        this.imageApiKey = imageApiKey.trim();
        this.restClient = RestClient.create();
        if (this.imageApiUrl.isBlank() != this.imageApiKey.isBlank()) {
            log.warn("Car image API requires both CAR_IMAGE_API_URL and CAR_IMAGE_API_KEY; API lookup is disabled");
        }
    }

    public CarImageResolution resolve(CarModel model) {
        return resolve(model, Set.of(), null);
    }

    public CarImageResolution resolve(CarModel model, Set<String> excludedUrls) {
        return resolve(model, excludedUrls, null);
    }

    public CarImageResolution resolve(CarModel model, Set<String> excludedUrls, String variant) {
        Set<String> excluded = excludedUrls == null ? Set.of() : new HashSet<>(excludedUrls);
        String make = model.getBrand().getName();
        String bodyType = resolveBodyType(model);

        String override = usable(model.getImageUrl(), excluded);
        if (override != null) {
            return new CarImageResolution(override, "override", bodyType, null, null, null);
        }

        String localImage = localImageUrl(model);
        if (usable(localImage, excluded) != null) {
            return new CarImageResolution(localImage, "local", bodyType, null, null, null);
        }

        for (ApiQuery query : apiQueries(make, model.getName(), variant)) {
            Optional<ApiImage> image = apiCache.computeIfAbsent(query, this::queryImageApi);
            if (image.isPresent() && usable(image.get().imageUrl(), excluded) != null) {
                ApiImage candidate = image.get();
                return new CarImageResolution(candidate.imageUrl(), "api", bodyType, null,
                    candidate.attribution(), candidate.licenseUrl());
            }
        }

        CarImageResolution siblingImage = findSameBrandBodyTypeImage(model, bodyType, excluded);
        if (siblingImage != null) {
            String reason = "No model-specific image was found; using a same-brand, same-body-type representative.";
            return new CarImageResolution(siblingImage.imageUrl(), "fallback", bodyType, reason,
                siblingImage.attribution(), siblingImage.licenseUrl());
        }

        String silhouetteUrl = silhouetteUrl(make, model.getName(), bodyType);
        if (usable(silhouetteUrl, excluded) != null) {
            String reason = "No model-specific or same-brand image source was available; generated a body-type silhouette.";
            return new CarImageResolution(silhouetteUrl, "silhouette", bodyType, reason, null, null);
        }
        throw new IllegalStateException("Could not resolve a car image for model " + model.getSlug());
    }

    private CarImageResolution findSameBrandBodyTypeImage(CarModel model, String bodyType, Set<String> excluded) {
        if (model.getBrand() == null || model.getBodyType() == null) {
            return null;
        }
        List<CarModel> siblings = modelRepository.findByBrandIdAndBodyTypeAndIdNotOrderByName(
            model.getBrand().getId(), model.getBodyType(), model.getId());
        for (CarModel sibling : siblings) {
            String override = usable(sibling.getImageUrl(), excluded);
            if (override != null) {
                return new CarImageResolution(override, "fallback", bodyType, null, null, null);
            }
            String local = usable(localImageUrl(sibling), excluded);
            if (local != null) {
                return new CarImageResolution(local, "fallback", bodyType, null, null, null);
            }
            ApiQuery query = new ApiQuery(model.getBrand().getName(), sibling.getName(), null);
            Optional<ApiImage> apiImage = apiCache.computeIfAbsent(query, this::queryImageApi);
            if (apiImage.isPresent() && usable(apiImage.get().imageUrl(), excluded) != null) {
                ApiImage candidate = apiImage.get();
                return new CarImageResolution(candidate.imageUrl(), "fallback", bodyType,
                    null, candidate.attribution(), candidate.licenseUrl());
            }
        }
        return null;
    }

    private Optional<ApiImage> queryImageApi(ApiQuery query) {
        if (imageApiUrl.isBlank() || imageApiKey.isBlank()) {
            return Optional.empty();
        }
        URI uri = UriComponentsBuilder.fromUriString(imageApiUrl)
            .queryParam("make", query.make())
            .queryParam("model", query.model())
            .queryParamIfPresent("variant", Optional.ofNullable(query.variant()))
            .build()
            .encode()
            .toUri();
        try {
            ApiImage response = restClient.get()
                .uri(uri)
                .headers(headers -> headers.setBearerAuth(imageApiKey))
                .retrieve()
                .body(ApiImage.class);
            if (response == null || !isHttpUrl(response.imageUrl()) || !isHttpUrl(response.licenseUrl())) {
                log.warn("Configured car image API returned an image without a valid URL and license URL for {} {}",
                    query.make(), query.model());
                return Optional.empty();
            }
            return Optional.of(response);
        } catch (RestClientException exception) {
            log.warn("Configured car image API lookup failed for {} {}: {}",
                query.make(), query.model(), exception.getMessage());
            return Optional.empty();
        }
    }

    private List<ApiQuery> apiQueries(String make, String modelName, String variant) {
        List<ApiQuery> queries = new ArrayList<>();
        addUnique(queries, new ApiQuery(make, modelName, variant));
        String normalizedModel = stripYearTags(modelName);
        String normalizedVariant = stripYearTags(variant);
        addUnique(queries, new ApiQuery(make, normalizedModel, normalizedVariant));
        addUnique(queries, new ApiQuery(make, normalizedModel, null));
        return queries;
    }

    private void addUnique(List<ApiQuery> queries, ApiQuery query) {
        if (query.model() != null && !query.model().isBlank() && !queries.contains(query)) {
            queries.add(query);
        }
    }

    private static String stripYearTags(String value) {
        return value == null ? null : value.replaceAll("\\s*\\[\\d{4}(?:-\\d{4})?\\]", "").trim();
    }

    private String localImageUrl(CarModel model) {
        String makeSlug = safeSlug(model.getBrand().getSlug());
        String modelSlug = safeSlug(model.getSlug());
        for (String extension : List.of(".png", ".webp", ".jpg", ".jpeg")) {
            String imageUrl = "/cars/" + makeSlug + "/" + modelSlug + extension;
            Resource image = resourceLoader.getResource("classpath:static" + imageUrl);
            if (image.exists()) {
                return imageUrl;
            }
        }
        return null;
    }

    private static String safeSlug(String value) {
        return value == null ? "" : value.toLowerCase()
            .replaceAll("[^a-z0-9]+", "-")
            .replaceAll("^-|-$", "");
    }

    private static String resolveBodyType(CarModel model) {
        String category = model.getCategory() == null ? "" : model.getCategory().toLowerCase();
        if (category.contains("supercar") || category.contains("hypercar")) return "supercar";
        if (category.contains("convertible") || category.contains("roadster") || category.contains("cabriolet")) {
            return "convertible";
        }
        if (category.contains("pickup")) return "pickup";
        if (category.contains("coupe")) return "coupe";

        String bodyType = model.getBodyType() == null ? "" : model.getBodyType().toLowerCase();
        if (bodyType.contains("hatch")) return "hatchback";
        if (bodyType.contains("sedan")) return "sedan";
        if (bodyType.contains("muv") || bodyType.contains("mpv") || bodyType.contains("van")) return "muv-mpv";
        if (bodyType.contains("coupe")) return "coupe";
        if (bodyType.contains("convertible")) return "convertible";
        if (bodyType.contains("supercar")) return "supercar";
        if (bodyType.contains("pickup")) return "pickup";
        return "suv";
    }

    private static String silhouetteUrl(String make, String model, String bodyType) {
        return UriComponentsBuilder.fromPath("/api/catalog/silhouettes/{bodyType}")
            .queryParam("make", make)
            .queryParam("model", model)
            .buildAndExpand(bodyType)
            .encode()
            .toUriString();
    }

    private static String usable(String url, Set<String> excluded) {
        return url == null || url.isBlank() || excluded.contains(url) ? null : url;
    }

    private static boolean isHttpUrl(String value) {
        if (value == null || value.isBlank()) return false;
        try {
            String scheme = URI.create(value).getScheme();
            return "http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme);
        } catch (IllegalArgumentException exception) {
            return false;
        }
    }

    public record CarImageResolution(
        String imageUrl,
        String imageSource,
        String bodyType,
        String reason,
        String attribution,
        String licenseUrl
    ) {}

    private record ApiQuery(String make, String model, String variant) {}

    private record ApiImage(String imageUrl, String attribution, String licenseUrl) {}
}
