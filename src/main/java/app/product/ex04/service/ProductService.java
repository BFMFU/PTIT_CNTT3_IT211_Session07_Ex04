package app.product.ex04.service;

import app.product.ex04.exception.ResourceNotFoundException;
import app.product.ex04.model.Product;
import app.product.ex04.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
public class ProductService {

    private final ProductRepository productRepository;

    @Autowired
    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }
    public Product getProductById(Long id) {
        // Tìm Product
        return productRepository.findById(id)
                .orElseThrow(() -> {
                    // Throw exception khi không tìm thấy
                    // @AfterThrowing AOP sẽ bắt ngay đây
                    throw new ResourceNotFoundException(
                            "Product", "id", id
                    );
                });
    }

    public Product getProductByName(String name) {
        Product product = productRepository.findByName(name);

        // Kiểm tra và throw
        if (product == null) {
            // @AfterThrowing AOP sẽ bắt ngay đây
            throw new ResourceNotFoundException(
                    "Product", "name", name
            );
        }

        return product;
    }

    public Product createProduct(Product product) {
        return productRepository.save(product);
    }

    public Product updateProduct(Long id, Product productDetails) {
        // Tìm Product cũ, nếu không tìm → throw exception
        Product existingProduct = getProductById(id); // Có thể throw

        // Cập nhật thông tin
        if (productDetails.getName() != null) {
            existingProduct.setName(productDetails.getName());
        }
        if (productDetails.getDescription() != null) {
            existingProduct.setDescription(productDetails.getDescription());
        }
        if (productDetails.getPrice() != null) {
            existingProduct.setPrice(productDetails.getPrice());
        }
        if (productDetails.getQuantity() != null) {
            existingProduct.setQuantity(productDetails.getQuantity());
        }

        return productRepository.save(existingProduct);
    }

    public void deleteProduct(Long id) {
        // Kiểm tra tồn tại, nếu không → throw exception
        if (!productRepository.existsById(id)) {
            // @AfterThrowing AOP sẽ bắt ngay đây
            throw new ResourceNotFoundException(
                    "Product", "id", id
            );
        }

        productRepository.deleteById(id);
    }
}

