package victor.testing.spring.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import victor.testing.spring.entity.Product;
import victor.testing.spring.entity.Supplier;
import victor.testing.spring.infra.SafetyApiClient;
import victor.testing.spring.repo.ProductRepo;
import victor.testing.spring.repo.SupplierRepo;
import victor.testing.spring.rest.dto.ProductDto;
import victor.testing.spring.rest.dto.ProductSearchCriteria;
import victor.testing.spring.rest.dto.ProductSearchResult;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentCaptor.forClass;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static victor.testing.spring.entity.ProductCategory.HOME;
import static victor.testing.spring.entity.ProductCategory.UNCATEGORIZED;

@ExtendWith(MockitoExtension.class)
public class ProductServiceAIGenTest {
  static final long PRODUCT_ID = 123L;
  static final String PRODUCT_NAME = "name";

  @Mock
  SupplierRepo supplierRepo;
  @Mock
  ProductRepo productRepo;
  @Mock
  SafetyApiClient safetyApiClient;
  @Mock
  ProductMapper productMapper;
  @Mock
  KafkaTemplate<String, ProductCreatedEvent> kafkaTemplate;
  @InjectMocks
  ProductService productService;

  @Test
  void createDefaultsToUncategorizedWhenCategoryMissing() {
    ProductDto productDto = ProductDto.builder()
        .name(PRODUCT_NAME)
        .barcode("barcode-safe")
        .supplierCode("S")
        .build();
    when(safetyApiClient.isSafe("barcode-safe")).thenReturn(true);
    when(supplierRepo.findByCode("S")).thenReturn(Optional.of(new Supplier().setCode("S")));
    when(productRepo.save(any())).thenReturn(new Product().setId(PRODUCT_ID));

    productService.createProduct(productDto);

    ArgumentCaptor<Product> productCaptor = forClass(Product.class);
    verify(productRepo).save(productCaptor.capture());
    assertThat(productCaptor.getValue().getCategory()).isEqualTo(UNCATEGORIZED);
  }

  @Test
  void createThrowsWhenSupplierNotFound() {
    ProductDto productDto = ProductDto.builder()
        .name(PRODUCT_NAME)
        .barcode("barcode-safe")
        .supplierCode("MISSING")
        .category(HOME)
        .build();
    when(safetyApiClient.isSafe("barcode-safe")).thenReturn(true);
    when(supplierRepo.findByCode("MISSING")).thenReturn(Optional.empty());

    assertThatThrownBy(() -> productService.createProduct(productDto))
        .isInstanceOf(java.util.NoSuchElementException.class);
  }

  @Test
  void getProductReturnsMappedDto() {
    Product product = new Product().setId(PRODUCT_ID).setName(PRODUCT_NAME);
    ProductDto expectedDto = ProductDto.builder().id(PRODUCT_ID).name(PRODUCT_NAME).build();
    when(productRepo.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
    when(productRepo.countByName(PRODUCT_NAME)).thenReturn(1);
    when(productMapper.toDto(product)).thenReturn(expectedDto);

    assertThat(productService.getProduct(PRODUCT_ID)).isEqualTo(expectedDto);
  }

  @Test
  void getProductThrowsWhenNotFound() {
    when(productRepo.findById(PRODUCT_ID)).thenReturn(Optional.empty());

    assertThatThrownBy(() -> productService.getProduct(PRODUCT_ID))
        .isInstanceOf(java.util.NoSuchElementException.class);
  }

  @Test
  void getProductThrowsWhenMultipleProductsShareTheName() {
    Product product = new Product().setId(PRODUCT_ID).setName(PRODUCT_NAME);
    when(productRepo.findById(PRODUCT_ID)).thenReturn(Optional.of(product));
    when(productRepo.countByName(PRODUCT_NAME)).thenReturn(2);

    assertThatThrownBy(() -> productService.getProduct(PRODUCT_ID))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Multiple products with the same name: " + PRODUCT_NAME);
  }

  @Test
  void searchProductDelegatesToRepo() {
    ProductSearchCriteria criteria = new ProductSearchCriteria();
    criteria.setName("Ab");
    List<ProductSearchResult> expected = List.of(ProductSearchResult.builder().id(PRODUCT_ID).name("xaBy").build());
    when(productRepo.search(criteria)).thenReturn(expected);

    assertThat(productService.searchProduct(criteria)).isEqualTo(expected);
  }

  @Test
  void deleteProductDelegatesToRepo() {
    productService.deleteProduct(PRODUCT_ID);

    verify(productRepo).deleteById(PRODUCT_ID);
  }
}

