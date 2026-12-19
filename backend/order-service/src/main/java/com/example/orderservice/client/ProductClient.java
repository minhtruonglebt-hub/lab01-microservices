package com.example.orderservice.client;
import com.example.orderservice.dto.ProductResponse; import org.springframework.beans.factory.annotation.Value; import org.springframework.stereotype.Component; import org.springframework.web.client.RestClient;
@Component public class ProductClient {
 private final RestClient client;
 public ProductClient(RestClient.Builder builder, @Value("${services.product.url:http://localhost:8081}") String url){this.client=builder.baseUrl(url).build();}
 public ProductResponse getProduct(Long id){return client.get().uri("/api/products/{id}",id).retrieve().body(ProductResponse.class);}
}
