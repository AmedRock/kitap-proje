package com.kitaptakas.istisna;

import com.kitaptakas.dto.ApiCevap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

/**
 * Bütün controller'larda fırlatılan hataları tek bir yerde yakalar
 * ve ApiCevap formatında anlaşılır bir cevaba çevirir.
 * Böylece controller ve servislerde try-catch yazmaya gerek kalmaz.
 */
@RestControllerAdvice
public class GlobalHataYakalayici {

    private static final Logger log = LoggerFactory.getLogger(GlobalHataYakalayici.class);

    /**
     * Projenin kendi hataları.
     * Çok biçimlilik: hata.getHttpDurumu() hatanın gerçek türüne göre
     * 404, 400 veya 403 döner.
     */
    @ExceptionHandler(UygulamaHatasi.class)
    public ResponseEntity<ApiCevap<Void>> uygulamaHatasiniYakala(UygulamaHatasi hata) {
        return ResponseEntity
                .status(hata.getHttpDurumu())
                .body(ApiCevap.hata(hata.getMessage()));
    }

    /** @Valid ile kontrol edilen istek verisi kurallara uymazsa (boş alan, hatalı e-posta ...). */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiCevap<Void>> dogrulamaHatasiniYakala(MethodArgumentNotValidException hata) {
        FieldError ilkHata = hata.getBindingResult().getFieldError();
        String mesaj = (ilkHata != null) ? ilkHata.getDefaultMessage() : "Gönderilen bilgiler geçersiz";

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiCevap.hata(mesaj));
    }

    /** İstek gövdesi okunamazsa (bozuk JSON, yanlış veri tipi). */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiCevap<Void>> okunamayanIstegiYakala(HttpMessageNotReadableException hata) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiCevap.hata("İstek verisi okunamadı"));
    }

    /** Adresteki değer yanlış tipteyse: /api/kopyalar/abc veya /api/raf?durum=YANLIS */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiCevap<Void>> yanlisTipiYakala(MethodArgumentTypeMismatchException hata) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiCevap.hata("Adresteki '" + hata.getName() + "' değeri geçersiz"));
    }

    /** Gönderilen dosya sunucunun sınırından (application.properties: 3 MB) büyükse. */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiCevap<Void>> buyukDosyayiYakala(MaxUploadSizeExceededException hata) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiCevap.hata("Fotoğraf en fazla 2 MB olabilir"));
    }

    /** Fotoğraf yükleme isteğinde "dosya" alanı yoksa ya da istek dosya biçiminde (multipart) değilse. */
    @ExceptionHandler({MissingServletRequestPartException.class, MultipartException.class})
    public ResponseEntity<ApiCevap<Void>> eksikDosyayiYakala(Exception hata) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiCevap.hata("Fotoğraf seçilmedi"));
    }

    /** Adres doğru ama istek türü yanlışsa: GET beklenen adrese DELETE gibi. */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiCevap<Void>> yanlisIstekTurunuYakala(HttpRequestMethodNotSupportedException hata) {
        return ResponseEntity
                .status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ApiCevap.hata("Bu adres " + hata.getMethod() + " isteğini desteklemiyor"));
    }

    /** İstek gövdesi JSON yerine başka bir biçimde gelirse. */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiCevap<Void>> yanlisIcerikTurunuYakala(HttpMediaTypeNotSupportedException hata) {
        return ResponseEntity
                .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .body(ApiCevap.hata("Gönderilen verinin biçimi desteklenmiyor"));
    }

    /** Olmayan bir adrese istek gelirse. */
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<ApiCevap<Void>> olmayanAdresiYakala(NoResourceFoundException hata) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(ApiCevap.hata("Böyle bir adres yok"));
    }

    /**
     * Veritabanı kaydı kabul etmezse. En sık sebep: aynı işlem aynı anda iki kez gönderilir (çift tıklama)
     * ve ikincisi tekil kurala takılır (aynı oy, aynı raf kaydı, aynı e-posta ...).
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiCevap<Void>> veritabaniKuraliniYakala(DataIntegrityViolationException hata) {
        log.warn("Veritabanı kaydı kabul etmedi: {}", hata.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(ApiCevap.hata("Kayıt yapılamadı: aynı kayıt zaten var ya da bilgiler geçersiz"));
    }

    /** Beklenmeyen bütün hatalar. Ayrıntı kullanıcıya gösterilmez, sadece loga yazılır. */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiCevap<Void>> beklenmeyenHatayiYakala(Exception hata) {
        log.error("Beklenmeyen hata", hata);

        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiCevap.hata("Sunucuda beklenmeyen bir hata oluştu"));
    }
}
