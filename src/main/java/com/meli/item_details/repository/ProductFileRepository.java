package com.meli.item_details.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.meli.item_details.api.exception.FileStorageException;
import com.meli.item_details.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Repository for managing product data stored in a JSON file.
 * Provides methods to initialize, find, search, save, update, delete, and list products.
 */
@Repository
@RequiredArgsConstructor
public class ProductFileRepository {

    private final ObjectMapper mapper;

    @Value("${app.storage.products-json}")
    private String productsPath;

    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private List<Product> cache = new ArrayList<>();
    private Long nextId = 1L;

    /**
     * Initializes the repository by loading products from the specified JSON file.
     * If the file does not exist, it creates an empty file.
     */
    public void init() {
        lock.writeLock().lock();
        try {
            Path path = ensureFile(productsPath);
            byte[] bytes = Files.readAllBytes(path);
            cache = mapper.readValue(bytes, new TypeReference<>() {
            });
            nextId = cache.stream()
                    .map(Product::getId)
                    .filter(Objects::nonNull)
                    .max(Long::compareTo)
                    .orElse(0L) + 1;
        } catch (IOException e) {
            throw new FileStorageException("Failed to initialize products from file", e);
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Ensures that the specified file exists. If it does not exist, it creates the necessary directories
     * and initializes the file with an empty JSON array.
     *
     * @param location the path to the file
     * @return the path to the ensured file
     * @throws IOException if an I/O error occurs
     */
    private Path ensureFile(String location) throws IOException {
        Path path = Path.of(location);
        if (Files.notExists(path)) {
            Files.createDirectories(path.getParent());
            Files.writeString(path, "[]");
        }
        return path;
    }

    /**
     * Finds a product by its ID.
     *
     * @param sku the SKU of the product
     * @return an Optional containing the product if found, or empty if not found
     */
    public Optional<Product> findBySku(String sku) {
        lock.readLock().lock();
        try {
            return cache.stream()
                    .filter(product -> product.getSku().equals(sku))
                    .findFirst();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Searches for products by title with pagination support.
     *
     * @param q      the search query (title)
     * @param offset the offset for pagination
     * @param limit  the maximum number of products to return
     * @return a list of products matching the search criteria
     */
    public List<Product> searchByTitle(String q, int offset, int limit) {
        lock.readLock().lock();
        try {
            return cache.stream()
                    .filter(product -> q == null || q.isBlank() || product.getTitle().toLowerCase().contains(q.toLowerCase()))
                    .skip(offset)
                    .limit(limit)
                    .toList();
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Saves a product to the repository. If the product does not have an ID, it assigns a new ID.
     * It also removes any existing product with the same ID or SKU before saving.
     *
     * @param p the product to save
     * @return the saved product
     */
    public Product save(Product p) {
        lock.writeLock().lock();
        try {
            if (p.getId() == null) p.setId(nextId++);
            cache.removeIf(x -> Objects.equals(x.getId(), p.getId())
                    || x.getSku().equalsIgnoreCase(p.getSku()));
            cache.add(p);
            persist();
            return p;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Updates an existing product in the repository.
     * This method is a convenience method that calls save.
     *
     * @param p the product to update
     */
    public void update(Product p) {
        save(p);
    }

    /**
     * Deletes a product by its SKU.
     * This method removes the product from the cache and persists the changes to the file.
     *
     * @param sku the SKU of the product to delete
     */
    public void deleteBySku(String sku) {
        lock.writeLock().lock();
        try {
            cache.removeIf(product -> product.getSku().equals(sku));
            persist();
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Finds all products in the repository.
     * This method returns a copy of the product list to avoid concurrent modification issues.
     *
     * @return a list of all products
     */
    public List<Product> findAll() {
        lock.readLock().lock();
        try {
            return new ArrayList<>(cache);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Persists the current state of the product cache to the JSON file.
     * This method writes the products to the file in a pretty-printed JSON format.
     */
    private void persist() {
        try {
            Path path = Paths.get(productsPath);
            byte[] bytes = mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(cache);
            Path tmp = Paths.get(productsPath + ".tmp");
            Files.write(tmp, bytes, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Files.move(tmp, path, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            throw new FileStorageException("Failed to persist products to file", e);
        }
    }

    /**
     * Returns the last modified time of the products file as a data version.
     * If the file cannot be accessed, it returns 0.
     *
     * @return the last modified time in milliseconds, or 0 if inaccessible
     */
    public Long dataVersion() {
        try {
            Path path = Paths.get(productsPath);
            return Files.getLastModifiedTime(path).toMillis();
        } catch (IOException e) {
            return 0L;
        }
    }
}
