package ru.codeportfolio;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MinIOContainer;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@AutoConfigureMockMvc
public abstract class IntegrationTestBase {

    private static final DockerImageName MINIO_IMAGE =
            DockerImageName.parse("pgsty/silo:RELEASE.2026-11-12T00-00-00Z")
                    .asCompatibleSubstituteFor("minio/minio");

    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");
    static final GenericContainer<?> redis = new GenericContainer<>("redis:7").withExposedPorts(6379);
    static final MinIOContainer minio = new MinIOContainer(MINIO_IMAGE);

    static {
        postgres.start();
        redis.start();
        minio.start();
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);

        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));

        registry.add("spring.minio.endpoint", minio::getS3URL);
        registry.add("spring.minio.access-key", minio::getUserName);
        registry.add("spring.minio.secret-key", minio::getPassword);
    }
}