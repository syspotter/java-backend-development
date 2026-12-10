package com.example.shop;

import static org.hamcrest.Matchers.hasItems;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ProductController.class)
@Import(ProductStore.class)
class ProductControllerTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ProductStore store;

    @Test
    void listFiltersByMaxPrice() throws Exception {
        mvc.perform(get("/api/products").param("maxPrice", "15000"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].name").value(hasItems("Notebook", "Pen")))
                .andExpect(jsonPath("$[?(@.name == 'Java Book')]").isEmpty());
    }

    @Test
    void unknownIdGivesProblemDetail() throws Exception {
        mvc.perform(get("/api/products/999"))
                .andExpect(status().isNotFound())
                .andExpect(header().string("Content-Type", "application/problem+json"))
                .andExpect(jsonPath("$.detail").value("Product 999 does not exist"));
    }

    @Test
    void createReturns201WithLocation() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Desk Lamp", "pricePaise": 89900}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("http://localhost/api/products/\\d+")))
                .andExpect(jsonPath("$.name").value("Desk Lamp"));
    }

    @Test
    void replaceUpdatesAnExistingProduct() throws Exception {
        long id = store.add(new ProductRequest("Pencil", 1_000)).id();

        mvc.perform(put("/api/products/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name": "Pencil HB", "pricePaise": 1200}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("Pencil HB"));
    }

    @Test
    void deleteReturns204AndThenTheProductIsGone() throws Exception {
        long id = store.add(new ProductRequest("Eraser", 500)).id();

        mvc.perform(delete("/api/products/{id}", id))
                .andExpect(status().isNoContent());
        mvc.perform(get("/api/products/{id}", id))
                .andExpect(status().isNotFound());
    }

    @Test
    void malformedJsonIsABadRequest() throws Exception {
        mvc.perform(post("/api/products")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\": "))
                .andExpect(status().isBadRequest());
    }
}
