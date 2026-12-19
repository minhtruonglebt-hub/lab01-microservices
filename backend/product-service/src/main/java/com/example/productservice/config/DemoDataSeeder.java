package com.example.productservice.config;

import com.example.productservice.entity.*;
import com.example.productservice.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.math.BigDecimal;
import java.util.List;

@Configuration
public class DemoDataSeeder {
    @Bean CommandLineRunner seedSportsShop(CategoryRepository categories, BrandRepository brands,
                                            ProductRepository products, ProductImageRepository images) {
        return args -> {
            if (products.count() > 0) return;
            Category ball = category("Bóng đá", categories), shoe = category("Giày đá bóng", categories), jersey = category("Áo đấu", categories), gear = category("Phụ kiện", categories);
            Brand nike = brand("Nike", brands), adidas = brand("Adidas", brands), puma = brand("Puma", brands), select = brand("Select", brands);
            Category training = category("Đồ tập luyện", categories);
            Brand mizuno = brand("Mizuno", brands);
            Object[][] rows = {
                    {"Bóng Select Numero 10", "Bóng thi đấu chất lượng cao, size 5", "850000", 24, ball, select},
                    {"Bóng Adidas UCL Club", "Bóng tập luyện họa tiết Champions League", "620000", 18, ball, adidas},
                    {"Bóng Nike Academy", "Bóng luyện tập bền bỉ", "790000", 16, ball, nike},
                    {"Giày Nike Mercurial Vapor 16", "Giày sân cỏ nhân tạo, đế TF", "2350000", 12, shoe, nike},
                    {"Giày Adidas Predator League", "Kiểm soát bóng chính xác", "2190000", 9, shoe, adidas},
                    {"Giày Puma Future Play", "Thiết kế nhẹ, linh hoạt", "1790000", 14, shoe, puma},
                    {"Áo đấu sân nhà 2026", "Vải thoáng khí, form thể thao", "690000", 30, jersey, nike},
                    {"Áo tập Adidas Tiro", "Áo tập luyện co giãn", "550000", 22, jersey, adidas},
                    {"Găng tay thủ môn Puma", "Độ bám tốt khi thi đấu", "990000", 8, gear, puma},
                    {"Tất đá bóng chống trượt", "Tất thể thao đệm êm", "180000", 40, gear, select},
                    {"Quần tập Mizuno", "Quần tập thể thao thoáng khí", "390000", 20, training, mizuno},
                    {"Áo tập Mizuno", "Áo tập nhẹ, thấm hút nhanh", "490000", 18, training, mizuno}
            };
            for (Object[] row : rows) {
                Product p = new Product(); p.setName((String)row[0]); p.setDescription((String)row[1]); p.setPrice(new BigDecimal((String)row[2])); p.setQuantity((Integer)row[3]); p.setActive(true); p.setCategory((Category)row[4]); p.setBrand((Brand)row[5]);
                products.save(p);
                ProductImage image = new ProductImage(); image.setProduct(p); image.setImageUrl("https://placehold.co/600x600/e9ebe1/193c2e?text=San+Co+Sport"); image.setPrimaryImage(true); images.save(image);
            }
        };
    }
    private Category category(String name, CategoryRepository repo) { Category c=new Category();c.setName(name);c.setDescription("Sản phẩm cửa hàng thể thao");return repo.save(c); }
    private Brand brand(String name, BrandRepository repo) { Brand b=new Brand();b.setName(name);b.setDescription("Thương hiệu thể thao");return repo.save(b); }
}
