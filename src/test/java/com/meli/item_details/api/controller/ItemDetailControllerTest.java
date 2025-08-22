package com.meli.item_details.api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meli.item_details.api.dto.*;
import com.meli.item_details.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
@DisplayName("ItemDetailController Tests")
class ItemDetailControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductService service;

    @InjectMocks
    private ItemDetailController controller;
    private final ObjectMapper mapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Nested
    @DisplayName("GET /api/items/{sku}")
    class GetItemDetail {
        @Test
        @DisplayName("should return item detail for existing sku")
        void returnsDetail() throws Exception {
            var dto = new ProductDetailDTO(1L, "sku1", "Title", "Desc", BigDecimal.TEN, "USD", 5, 2, 4.4,
                    new SellerDTO(1L, "nick", 10, 5), new CategoryDTO(2L, "C1", "Cat"),
                    Collections.emptyList(), Collections.emptyList(), Collections.emptyList());
            var result = new DetailResultDTO(dto, "etag1", false);
            Mockito.when(service.getDetail(eq("sku1"), any(), any())).thenReturn(result);

            mockMvc.perform(get("/api/items/sku1"))
                    .andExpect(status().isOk())
                    .andExpect(header().string("ETag", '"' + result.eTag() + '"'))
                    .andExpect(jsonPath("$.sku").value("sku1"))
                    .andExpect(jsonPath("$.title").value("Title"));
        }

        @Test
        @DisplayName("should return 400 for blank sku")
        void badRequestBlankSku() throws Exception {
            mockMvc.perform(get("/api/items/{sku}", " "))
                    .andExpect(status().isBadRequest());
        }

        @Test
        @DisplayName("should return 304 when not modified")
        void notModified() throws Exception {
            var result = new DetailResultDTO(null, "etag2", true);
            Mockito.when(service.getDetail(eq("sku2"), any(), any())).thenReturn(result);
            mockMvc.perform(get("/api/items/sku2").header("if-none-match", "etag2"))
                    .andExpect(status().isNotModified())
                    .andExpect(header().string("ETag", '"' + result.eTag() + '"'));
        }
    }

    @Nested
    @DisplayName("GET /api/items")
    class SearchItems {
        @Test
        @DisplayName("should return paged summaries")
        void returnsSummaries() throws Exception {
            var s1 = new ProductSummaryDTO(1L, "s1", "T1", BigDecimal.ONE, "USD", 1, 4.0, null);
            var page = new PageImpl<>(List.of(s1), PageRequest.of(0, 10), 1);
            Mockito.when(service.search("q", 0, 10)).thenReturn(page);

            mockMvc.perform(get("/api/items").param("q", "q"))
                    .andExpect(status().isFound())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].sku").value("s1"))
                    .andExpect(jsonPath("$.totalElements").value(1));
        }
    }

    @Nested
    @DisplayName("GET /api/items/{sku}/reviews")
    class GetReviews {
        @Test
        @DisplayName("should return paged reviews")
        void returnsReviews() throws Exception {
            var r = new ReviewDTO(1L, "aut", 5, "cmt", OffsetDateTime.now());
            var page = new PageImpl<>(List.of(r), PageRequest.of(0, 10), 1);
            Mockito.when(service.getReviews("sku1", 0, 10)).thenReturn(page);

            mockMvc.perform(get("/api/items/sku1/reviews"))
                    .andExpect(status().isFound())
                    .andExpect(jsonPath("$.content", hasSize(1)))
                    .andExpect(jsonPath("$.content[0].author").value("aut"));
        }
    }

    @Nested
    @DisplayName("POST /api/items")
    class CreateItem {
        @Test
        @DisplayName("should create new item and return detail")
        void createsItem() throws Exception {
            var req = new UpsertProductRequest("sku2","T2",BigDecimal.ONE,"USD",1,0,"d",null,null,null,null,null);
            var dto = new ProductDetailDTO(2L, "sku2", "T2", "d", BigDecimal.ONE, "USD",1,0,0.0,null,null,Collections.emptyList(),Collections.emptyList(),Collections.emptyList());
            Mockito.when(service.upsert(any())).thenReturn(dto);

            mockMvc.perform(post("/api/items")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.sku").value("sku2"));
        }
    }

    @Nested
    @DisplayName("PUT /api/items/{sku}")
    class UpdateItem {
        @Test
        @DisplayName("should update existing item")
        void updatesItem() throws Exception {
            var req = new UpsertProductRequest("ignored","T3",BigDecimal.ONE,"USD",2,1,"d3",null,null,null,null,null);
            var dto = new ProductDetailDTO(3L, "sku3", "T3", "d3", BigDecimal.ONE, "USD",2,1,0.0,null,null,Collections.emptyList(),Collections.emptyList(),Collections.emptyList());
            Mockito.when(service.upsert(any())).thenReturn(dto);

            mockMvc.perform(put("/api/items/sku3")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(req)))
                    .andExpect(status().isAccepted())
                    .andExpect(jsonPath("$.sku").value("sku3"));
        }
    }

    @Nested
    @DisplayName("DELETE /api/items/{sku}")
    class DeleteItem {
        @Test
        @DisplayName("should delete item and return no content")
        void deletesItem() throws Exception {
            Mockito.doNothing().when(service).delete("sku4");
            mockMvc.perform(delete("/api/items/sku4"))
                    .andExpect(status().isNoContent());
        }
    }

    @Nested
    @DisplayName("POST /api/items/{sku}/reviews")
    class AddReview {
        @Test
        @DisplayName("should add review and return created review")
        void addsReview() throws Exception {
            var req = new CreateReviewRequest("a",5,"c");
            var dto = new ReviewDTO(5L,"a",5,"c",OffsetDateTime.now());
            Mockito.when(service.addReview(eq("sku5"), any())).thenReturn(dto);

            mockMvc.perform(post("/api/items/sku5/reviews")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(mapper.writeValueAsString(req)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.comment").value("c"));
        }
    }
}
