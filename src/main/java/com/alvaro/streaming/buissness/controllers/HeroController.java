package com.alvaro.streaming.buissness.controllers;

import com.alvaro.streaming.buissness.entities.Nosotros;
import com.alvaro.streaming.buissness.entities.PlataformImg;
import com.alvaro.streaming.buissness.entities.SectionImage;
import com.alvaro.streaming.buissness.entities.api.dto.CardResponse;
import com.alvaro.streaming.buissness.entities.api.dto.ProductDtoResp;
import com.alvaro.streaming.buissness.repositories.HeroRepository;
import com.alvaro.streaming.buissness.repositories.PlataformImgRepository;
import com.alvaro.streaming.buissness.services.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@CrossOrigin("*")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class HeroController {

    @Autowired
    private StorageService storage;

    @GetMapping("/hero")
    public ResponseEntity<?> list() {
        return ResponseEntity.ok().body(storage.getHero());
    }

    @GetMapping("/plataforms")
    public ResponseEntity<?> listOfPlataforms() {
        List<CardResponse> plataformImgs = storage.getCards();
        return ResponseEntity.ok().body(plataformImgs);
    }

    @GetMapping("/section-image/{tipo}")
    public ResponseEntity<?> sectionImage(@PathVariable Long tipo) {
        Optional<SectionImage> image = storage.getSection(tipo);
        return ResponseEntity.ok().body(image.orElseThrow(RuntimeException::new));
    }

    @GetMapping("/nosotros/{tipo}")
    public ResponseEntity<?> nosotros(@PathVariable Long tipo) {
        List<Nosotros> image = storage.getNosotros(tipo);
        return ResponseEntity.ok().body(image);
    }

    @GetMapping("/images-inicio/{tipo}")
    public ResponseEntity<?> authicio(@PathVariable Long tipo) {
        List<SectionImage> image = storage.getSectionImages(tipo);
        return ResponseEntity.ok().body(image);
    }

    // (Opcional) Subida via backend
    @PostMapping(value="/upload", consumes= MediaType.MULTIPART_FORM_DATA_VALUE)
    public Map<String,String> upload(@RequestPart("file") MultipartFile file) throws IOException {
        String key = "slides/" + UUID.randomUUID() + "-" + file.getOriginalFilename();
        storage.put(key, file.getBytes(), file.getContentType());
        return Map.of("key", key);
    }

    // (Opcional) Subida directa desde Angular (PUT presignado)
    @PostMapping("/signed-upload")
    public Map<String,String> signedUpload(@RequestParam String filename,
                                           @RequestParam String contentType) throws URISyntaxException {
        String key = "slides/" + UUID.randomUUID() + "-" + filename;
        var putUrl = storage.signPut(key, contentType, Duration.ofMinutes(10));
        return Map.of("key", key, "putUrl", putUrl.toString());
    }
}