package com.wheelo.controller;

import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.Map;

@RestController
@RequestMapping("/api/catalog/silhouettes")
public class CarSilhouetteController {
    private static final Map<String, String> BODY_PATHS = Map.of(
        "hatchback", "M110 300 L127 252 Q135 232 158 224 L225 190 Q241 182 269 182 L393 182 Q420 182 441 202 L492 249 L552 258 Q581 264 594 289 L605 321 L586 330 L145 330 L112 320 Z",
        "sedan", "M94 300 L112 258 Q122 235 151 228 L229 194 Q247 185 278 185 L425 185 Q450 185 470 203 L516 250 L567 260 Q590 266 601 291 L608 321 L585 330 L126 330 L96 321 Z",
        "suv", "M96 300 L111 241 Q117 218 143 214 L177 211 L217 173 Q232 159 257 159 L418 159 Q444 159 462 181 L502 229 L560 240 Q587 246 600 278 L608 321 L585 330 L126 330 L97 321 Z",
        "muv-mpv", "M87 300 L100 237 Q106 211 137 207 L175 205 L211 166 Q228 150 254 150 L434 150 Q459 150 477 176 L514 222 L566 232 Q591 238 602 272 L610 321 L587 330 L116 330 L88 321 Z",
        "coupe", "M112 300 L132 256 Q143 234 169 228 L258 188 Q278 180 311 180 L426 180 Q452 180 473 202 L520 250 L564 259 Q590 265 601 291 L607 321 L585 330 L142 330 L112 321 Z",
        "convertible", "M108 300 L129 258 Q141 236 168 229 L225 205 L260 198 L427 198 Q451 198 472 216 L520 252 L563 260 Q589 266 601 292 L607 321 L585 330 L140 330 L109 321 Z",
        "supercar", "M103 300 L130 264 L200 245 L271 203 Q293 190 326 190 L438 190 L492 244 L561 259 Q589 265 601 292 L606 321 L584 330 L132 330 L103 321 Z",
        "pickup", "M91 300 L108 245 Q115 222 143 217 L182 215 L217 177 Q233 161 258 161 L367 161 L385 216 L505 216 L505 244 L563 254 Q590 261 601 291 L608 321 L585 330 L121 330 L92 321 Z"
    );

    @GetMapping(value="/{bodyType}", produces="image/svg+xml")
    public ResponseEntity<String> silhouette(
        @PathVariable String bodyType,
        @RequestParam(defaultValue="") String make,
        @RequestParam(defaultValue="") String model
    ) {
        String path = BODY_PATHS.getOrDefault(bodyType.toLowerCase(), BODY_PATHS.get("suv"));
        String svg = """
            <svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 720 480" role="img">
              <defs>
                <linearGradient id="glass" x1="0" x2="0" y1="0" y2="1">
                  <stop offset="0" stop-color="#f8fafc" stop-opacity=".85"/>
                  <stop offset="1" stop-color="#cbd5e1" stop-opacity=".35"/>
                </linearGradient>
              </defs>
              <ellipse cx="360" cy="337" rx="245" ry="21" fill="#172033" opacity=".14"/>
              <path d="%s" fill="#566174" stroke="#394456" stroke-width="8" stroke-linejoin="round"/>
              <path d="M224 220 L268 194 L387 194 L425 220 L445 246 L195 246 Z" fill="url(#glass)" stroke="#394456" stroke-width="6" stroke-linejoin="round"/>
              <path d="M455 222 L431 194 L419 194 L450 246 L492 246 Z" fill="url(#glass)" stroke="#394456" stroke-width="6" stroke-linejoin="round"/>
              <path d="M112 300 L164 298 M548 290 L590 298" stroke="#f8fafc" stroke-width="10" stroke-linecap="round"/>
              <path d="M130 320 L577 320" stroke="#cbd5e1" stroke-width="5" opacity=".75"/>
              <circle cx="211" cy="319" r="44" fill="#242b37"/>
              <circle cx="211" cy="319" r="24" fill="#cbd5e1"/>
              <circle cx="211" cy="319" r="10" fill="#758195"/>
              <circle cx="510" cy="319" r="44" fill="#242b37"/>
              <circle cx="510" cy="319" r="24" fill="#cbd5e1"/>
              <circle cx="510" cy="319" r="10" fill="#758195"/>
              <text x="360" y="410" text-anchor="middle" fill="#30394a" font-family="Arial, sans-serif" font-size="25" font-weight="700">%s %s</text>
            </svg>
            """.formatted(path, escapeXml(make), escapeXml(model));
        return ResponseEntity.ok()
            .contentType(MediaType.valueOf("image/svg+xml"))
            .cacheControl(CacheControl.maxAge(Duration.ofDays(1)).cachePublic())
            .body(svg);
    }

    private static String escapeXml(String value) {
        return value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
            .replace("\"", "&quot;").replace("'", "&apos;");
    }
}
