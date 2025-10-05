package fr.guerin.products.api;

import fr.guerin.products.api.mapper.ProductMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@SpringBootTest
@ActiveProfiles("test")
class ProductsBackApplicationTests {

	@MockitoBean
	ProductMapper productMapper;

	@Test
	void contextLoads() {
	}

}
