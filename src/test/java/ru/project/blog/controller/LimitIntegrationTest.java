package ru.project.blog.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class LimitIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @BeforeEach
    void setup() {
        jdbcTemplate.execute("DELETE FROM comments");
        jdbcTemplate.execute("DELETE FROM post_tags");
        jdbcTemplate.execute("DELETE FROM posts");
        jdbcTemplate.execute("""
                INSERT INTO posts (id, title, text, likes_count, image)
                VALUES (1, 'Пост для проверки лимита фото', 'Текст', 0, NULL)
                """);
    }

    @Test
    void uploadImage_within5MbLimit_succeeds() {
        // Создаём файл размером ровно 4 МБ (в пределах лимита 5 МБ)
        byte[] validFileBytes = new byte[4 * 1024 * 1024];
        HttpEntity<MultiValueMap<String, Object>> requestEntity =
                buildMultipartRequest(validFileBytes);

        ResponseEntity<Void> response = restTemplate.exchange(
                "/api/posts/1/image",
                HttpMethod.PUT,
                requestEntity,
                Void.class
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test
    void uploadImage_exceeding5MbLimit_rejectedByTomcat() {
        // Создаём файл размером 6 МБ (превышает max-file-size=5MB)
        byte[] oversizedFileBytes = new byte[6 * 1024 * 1024];
        HttpEntity<MultiValueMap<String, Object>> requestEntity = buildMultipartRequest(oversizedFileBytes);

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/posts/1/image",
                HttpMethod.PUT,
                requestEntity,
                String.class
        );

        // Встроенный Tomcat отклоняет запрос (413 Payload Too Large или 500 при сбросе соединения)
        assertTrue(
                response.getStatusCode() == HttpStatus.PAYLOAD_TOO_LARGE
                        || response.getStatusCode().is4xxClientError()
                        || response.getStatusCode().is5xxServerError(),
                "Ожидалось отклонение файла больше 5 МБ, но получен статус: " + response.getStatusCode()
        );
    }

    // Вспомогательный приватный метод для упаковки массива байт в запрос
    private HttpEntity<MultiValueMap<String, Object>> buildMultipartRequest(byte[] content) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        // Оборачиваем массив байт в ByteArrayResource с именем файла
        ByteArrayResource fileResource = new ByteArrayResource(content) {
            @Override
            public String getFilename() {
                return "test-image.jpg";
            }
        };

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("image", fileResource);

        return new HttpEntity<>(body, headers);
    }
}
