package com.example.shop;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
@Import(MongoTestConfig.class)
class ProductApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductRepository repository;

    @Test
    void derivedQueryFiltersAndSorts() throws Exception {
        mvc.perform(get("/api/products").param("category", "stationery"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(contains("Pen", "Notebook")));
    }

    @Test
    void queryMatchesAnElementOfAnArray() {
        assertThat(repository.findByTags("spring"))
                .extracting(Product::name)
                .containsExactly("Spring in Practice");
    }

    @Test
    void jsonQueryReadsANestedField() {
        assertThat(repository.findByAuthor("Asha Rao"))
                .extracting(Product::name)
                .containsExactly("Java Book");
    }

    @Test
    void createdProductGetsAnIdAndLocation() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Desk Lamp", "category": "lamps", "pricePaise": 89900,
                                 "tags": ["led"], "attributes": {"watts": "9"}}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isString())
                .andExpect(jsonPath("$.attributes.watts").value("9"));
    }

    @Test
    void reviewIsPushedIntoTheDocument() throws Exception {
        Product lamp = repository.save(new Product(null, "Floor Lamp", "lamps", 149_900,
                List.of(), Map.of(), List.of()));

        mvc.perform(post("/api/products/{id}/reviews", lamp.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author": "meera", "stars": 5, "text": "Bright and quiet"}
                                """))
                .andExpect(status().isNoContent());

        assertThat(repository.findById(lamp.id()).orElseThrow().reviews())
                .containsExactly(new Product.Review("meera", 5, "Bright and quiet"));
    }

    @Test
    void reviewForAnUnknownProductIs404() throws Exception {
        mvc.perform(post("/api/products/{id}/reviews", "000000000000000000000000")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"author": "ravi", "stars": 1, "text": "?"}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void aggregationGroupsByCategory() throws Exception {
        mvc.perform(get("/api/products/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.category == 'books')].products").value(contains(2)))
                .andExpect(jsonPath("$[?(@.category == 'books')].averagePricePaise").value(contains(54_900.0)));
    }
}
