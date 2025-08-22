package com.meli.item_details.repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meli.item_details.model.Product;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("ProductFileRepository Tests")
class ProductFileRepositoryTest {
    private ProductFileRepository repository;

    @TempDir
    Path tempDir;

    private Path storageFile;

    @BeforeEach
    void setUp() {
        var mapper = new ObjectMapper();
        repository = new ProductFileRepository(mapper);
        storageFile = tempDir.resolve("products.json");
        // inject storage path
        org.springframework.test.util.ReflectionTestUtils.setField(repository, "productsPath", storageFile.toString());
    }

    @AfterEach
    void cleanupStorageDir() throws IOException {
        // Remove all files under tempDir so the directory can be deleted by JUnit
        Files.walk(tempDir, 1)
                .filter(p -> !p.equals(tempDir))
                .forEach(p -> {
                    try {
                        Files.deleteIfExists(p);
                    } catch (IOException ignored) {
                        // Ignore deletion errors
                    }
                });
    }

    @Nested
    @DisplayName("init()")
    class Init {
        @Test
        @DisplayName("should create storage file and load empty cache if none exists")
        void createsFileAndEmptyCache() {
            // storageFile does not exist
            repository.init();

            assertThat(Files.exists(storageFile)).isTrue();
            assertThat(repository.findAll()).isEmpty();
        }
    }

    @Nested
    @DisplayName("init() with nested path")
    class InitNestedPath {
        @Test
        @DisplayName("should create nested directories and storage file when path contains subfolders")
        void createsNestedDirsAndFile() {
            Path nested = tempDir.resolve("dir1/dir2/products.json");
            org.springframework.test.util.ReflectionTestUtils.setField(repository, "productsPath", nested.toString());
            repository.init();
            assertThat(Files.exists(nested)).isTrue();
            assertThat(Files.isDirectory(nested.getParent())).isTrue();
        }
    }

    @Nested
    @DisplayName("save() and findBySku()")
    class SaveAndFind {
        @BeforeEach
        void initRepo() {
            repository.init();
        }

        @Test
        @DisplayName("should assign id and persist product")
        void assignsIdAndPersists() throws IOException {
            var p = Product.builder()
                    .sku("sku1")
                    .title("Title1")
                    .description("Desc")
                    .price(BigDecimal.TEN)
                    .currency("USD")
                    .availableQuantity(1)
                    .soldQuantity(0)
                    .ratingAverage(0.0)
                    .build();

            Product saved = repository.save(p);

            assertThat(saved.getId()).isNotNull();
            Optional<Product> found = repository.findBySku("sku1");
            assertThat(found).isPresent().get().isEqualTo(saved);
            // file persisted contains JSON array
            String content = Files.readString(storageFile);
            assertThat(content).contains("sku1");
        }

        @Test
        @DisplayName("findBySku should return empty if not found")
        void findBySkuNotFound() {
            Optional<Product> found = repository.findBySku("unknown");
            assertThat(found).isEmpty();
        }
    }

    @Nested
    @DisplayName("searchByTitle()")
    class SearchByTitle {
        @BeforeEach
        void prepareData() {
            repository.init();
            var p1 = Product.builder().sku("s1").title("Apple").description("")
                    .price(BigDecimal.ONE).currency("USD").availableQuantity(1).soldQuantity(0).ratingAverage(0.0).build();
            var p2 = Product.builder().sku("s2").title("Banana").description("")
                    .price(BigDecimal.ONE).currency("USD").availableQuantity(1).soldQuantity(0).ratingAverage(0.0).build();
            var p3 = Product.builder().sku("s3").title("Cherry").description("")
                    .price(BigDecimal.ONE).currency("USD").availableQuantity(1).soldQuantity(0).ratingAverage(0.0).build();
            repository.save(p1);
            repository.save(p2);
            repository.save(p3);
        }

        @ParameterizedTest(name = "query={0}, offset={1}, limit={2}, expected={3}")
        @CsvSource({
                "null,0,10,3",
                " ,0,10,3",
                "a,0,10,2",
                "a,1,1,1",
                "b,0,1,1"
        })
        @DisplayName("should filter and page results by title")
        void filtersAndPages(String query, int offset, int limit, int expected) {
            String q = "null".equals(query) ? null : query;
            List<Product> results = repository.searchByTitle(q, offset, limit);
            assertThat(results).hasSize(expected);
        }
    }

    @Nested
    @DisplayName("deleteBySku()")
    class DeleteBySku {
        @BeforeEach
        void prepareData() {
            repository.init();
            repository.save(Product.builder().sku("d1").title("X").description("")
                    .price(BigDecimal.ONE).currency("USD").availableQuantity(1).soldQuantity(0).ratingAverage(0.0).build());
        }

        @Test
        @DisplayName("should remove product and persist")
        void removesProduct() throws IOException {
            repository.deleteBySku("d1");
            assertThat(repository.findAll()).isEmpty();
            String content = Files.readString(storageFile);
            assertThat(content).doesNotContain("d1");
        }
    }

    @Nested
    @DisplayName("update()")
    class Update {
        @BeforeEach
        void prepareData() {
            repository.init();
            repository.save(Product.builder().sku("u1").title("Old").description("")
                    .price(BigDecimal.ONE).currency("USD").availableQuantity(1).soldQuantity(0).ratingAverage(0.0).build());
        }

        @Test
        @DisplayName("should update existing product fields")
        void updatesProduct() {
            var existing = repository.findBySku("u1").orElseThrow();
            existing.setTitle("New");
            repository.update(existing);
            var found = repository.findBySku("u1").orElseThrow();
            assertThat(found.getTitle()).isEqualTo("New");
        }

        @Test
        @DisplayName("should update existing product fields and persist to file")
        void updatesProductAndPersist() throws IOException {
            var existing = repository.findBySku("u1").orElseThrow();
            existing.setTitle("New");
            repository.update(existing);
            var found = repository.findBySku("u1").orElseThrow();
            assertThat(found.getTitle()).isEqualTo("New");
            // file should reflect update
            String content = Files.readString(storageFile);
            assertThat(content).contains("New");
        }
    }

    @Nested
    @DisplayName("dataVersion()")
    class DataVersion {
        @BeforeEach
        void initRepo() {
            repository.init();
        }

        @Test
        @DisplayName("should return non-zero version when file exists")
        void nonZeroWhenFileExists() {
            Long version = repository.dataVersion();
            assertThat(version).isGreaterThan(0L);
        }

        @Test
        @DisplayName("should return 0 when file path is invalid")
        void zeroWhenInvalidPath() {
            // inject invalid path
            org.springframework.test.util.ReflectionTestUtils.setField(repository, "productsPath", tempDir.resolve("no_such.json").toString());
            Long version = repository.dataVersion();
            assertThat(version).isZero();
        }
    }

    @Nested
    @DisplayName("findAll()")
    class FindAll {
        @Test
        @DisplayName("should return empty list when no products")
        void emptyWhenNone() {
            repository.init();
            assertThat(repository.findAll()).isEmpty();
        }
    }
}
