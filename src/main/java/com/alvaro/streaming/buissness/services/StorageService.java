package com.alvaro.streaming.buissness.services;

import com.alvaro.streaming.buissness.entities.Hero;
import com.alvaro.streaming.buissness.entities.Nosotros;
import com.alvaro.streaming.buissness.entities.SectionImage;
import com.alvaro.streaming.buissness.entities.api.dto.CardResponse;
import com.alvaro.streaming.buissness.entities.api.dto.ProductDtoResp;
import com.alvaro.streaming.buissness.repositories.HeroRepository;
import com.alvaro.streaming.buissness.repositories.NosotrosRepository;
import com.alvaro.streaming.buissness.repositories.PlataformImgRepository;
import com.alvaro.streaming.buissness.repositories.SectionImageRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedGetObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.model.PutObjectPresignRequest;

import java.net.URI;
import java.net.URISyntaxException;
import java.time.Duration;
import java.util.List;
import java.util.Optional;

@Service
public class StorageService {

    @Autowired
    private HeroRepository repo;   // JPA sobre MySQL
    @Autowired
    private PlataformImgRepository repoPlatImg;   // JPA sobre MySQL
    @Autowired
    private SectionImageRepository repoSectionImage;   // JPA sobre MySQL
    @Autowired
    private NosotrosRepository repoNosotros;   // JPA sobre MySQL

    @Autowired
    private S3Client s3;
    @Autowired
    private S3Presigner presigner;

    @Value("${app.storage.bucket}") String bucket;
    @Value("${app.storage.bucket.plataforms}") String bucketPlataforms;
    @Value("${app.storage.bucket.her.title}") String bucketHeroTitle;
    @Value("${app.storage.bucket.section}") String bucketSection;
    @Value("${app.storage.bucket.nosotros}") String bucketNosotros;

    @Transactional(readOnly = true)
    public List<Hero> getHero(){
        return repo.findAllByActivateTrueOrderByOrderAsc().stream().map(s -> {
            URI url = null;
            try{
                url = signGet(s.getImageKey(), Duration.ofHours(6), bucket);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }

            URI urlTitle = null;
            try {
                urlTitle = signGet(s.getTitle(), Duration.ofHours(6), bucketHeroTitle);
            }catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }

            URI urlMovil = null;
            try{
                urlMovil = signGet(s.getImageUrlMobile(), Duration.ofHours(6), bucket);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }

            s.setImageKey(url.toString());
            s.setTitle(urlTitle.toString());
            s.setImageUrlMobile(urlMovil.toString());
            return s;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<CardResponse> getCards(){
        return repoPlatImg.findAllByActivateTrueOrderByOrderAsc().stream().map(s ->{
            URI url = null;
            try {
                url = this.signGet(s.getImage(), Duration.ofHours(6), bucketPlataforms);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
            ProductDtoResp prod = new ProductDtoResp(s.getProduct().getId(),s.getProduct().getProducName(), s.getProduct().getPrice());

            return new CardResponse(s.getId(), prod, url.toString());
        }).toList();
    }

    @Transactional(readOnly = true)
    //Esto es para las plataformas que estan debajo del hero
    public Optional<SectionImage> getSection(Long tipo) {
        Optional<SectionImage> section = repoSectionImage.findByTipo(tipo);

        if (section.isPresent()) {
            URI url = null;
            try {
                url = this.signGet(section.get().getImageUrl(), Duration.ofHours(6), bucketSection);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
            section.get().setImageUrl(url.toString());
        }
        return section;
    }

    @Transactional(readOnly = true)
    //Esto es para las plataformas que estan debajo del hero
    public List<Nosotros> getNosotros(Long tipo) {
        return repoNosotros.findByTipo(tipo).stream().map(s ->{
            URI url = null;

            try {
                url = signGet(s.getImageUrl(), Duration.ofHours(6), bucketNosotros);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }
            s.setImageUrl(url.toString());
            return s;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<SectionImage> getSectionImages(Long tipo) {
        return repoSectionImage.listByTipo(tipo).stream().map(s -> {
            URI url = null;
            try{
                url = signGet(s.getImageUrl(), Duration.ofHours(6), bucketSection);
            } catch (URISyntaxException e) {
                throw new RuntimeException(e);
            }

            s.setImageUrl(url.toString());
            return s;
        }).toList();
    }

    //Esto es para las plataformas que estan debajo del hero
    public URI getHeroTitle(String key, Duration ttl) throws URISyntaxException {
        var getReq = GetObjectRequest.builder()
                .bucket(bucketHeroTitle)
                .key(key)
                .build();

        var presignReq = GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(getReq)
                .build();

        PresignedGetObjectRequest signed = presigner.presignGetObject(presignReq);
        return signed.url().toURI(); // listo para <img src="">
    }

    public URI signPut(String key, String contentType, Duration ttl) throws URISyntaxException {
        var putReq = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType) // ⚠ debe coincidir al subir
                .build();

        var presignReq = PutObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .putObjectRequest(putReq)
                .build();

        PresignedPutObjectRequest signed = presigner.presignPutObject(presignReq);
        return signed.url().toURI(); // Angular puede hacer PUT directo aquí
    }

    public void put(String key, byte[] bytes, String contentType) {
        var putReq = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType(contentType)
                .build();
        s3.putObject(putReq, RequestBody.fromBytes(bytes));
    }

    public boolean exists(String key) {
        try {
            s3.headObject(b -> b.bucket(bucket).key(key));
            return true;
        } catch (software.amazon.awssdk.services.s3.model.S3Exception e) {
            return false; // 404 u otro
        }
    }

    private URI signGet(String key, Duration ttl, String bucket) throws URISyntaxException {
        var getReq = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();

        var presignReq = GetObjectPresignRequest.builder()
                .signatureDuration(ttl)
                .getObjectRequest(getReq)
                .build();

        PresignedGetObjectRequest signed = presigner.presignGetObject(presignReq);
        return signed.url().toURI(); // listo para <img src="">
    }

}
