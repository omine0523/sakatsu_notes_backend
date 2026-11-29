package com.sakatsu.notes;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SakatsuNotesApiTest {

    @Autowired
    MockMvc mvc;

    @Autowired
    ObjectMapper om;

    @Test
    void フロントのオリジンからのCORSプリフライトは許可され他のオリジンは拒否される() throws Exception {
        mvc.perform(options("/api/saunas")
                        .header("Origin", "http://localhost:3000")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "Content-Type"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:3000"));

        mvc.perform(options("/api/saunas")
                        .header("Origin", "http://evil.example.com")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }

    @Test
    void 記録を書くと行きたいリストが行ったになり集計に反映される() throws Exception {
        long saunaId = createSauna("テストの湯");

        mvc.perform(post("/api/wishlist").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("saunaId", saunaId, "status", "NEXT", "priority", 3))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("NEXT"));

        mvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(json(visit(saunaId, 4))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.saunaName").value("テストの湯"));
        mvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON)
                        .content(json(visit(saunaId, 5))))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/wishlist").param("status", "VISITED"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].saunaId").value(saunaId));

        mvc.perform(get("/api/saunas/{id}", saunaId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.visitCount").value(2))
                .andExpect(jsonPath("$.averageOverall").value(4.5))
                .andExpect(jsonPath("$.wishlistStatus").value("VISITED"));
    }

    @Test
    void 同じ施設を行きたいリストに二重登録すると409() throws Exception {
        long saunaId = createSauna("二重の湯");
        String body = json(Map.of("saunaId", saunaId, "status", "WANT", "priority", 2));
        mvc.perform(post("/api/wishlist").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/wishlist").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void 評価が範囲外なら400でフィールドエラーを返す() throws Exception {
        long saunaId = createSauna("検証の湯");
        Map<String, Object> bad = new java.util.HashMap<>(visit(saunaId, 6));
        mvc.perform(post("/api/visits").contentType(MediaType.APPLICATION_JSON).content(json(bad)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.overall").exists());
    }

    @Test
    void 施設を削除すると404になる() throws Exception {
        long saunaId = createSauna("消える湯");
        mvc.perform(delete("/api/saunas/{id}", saunaId)).andExpect(status().isNoContent());
        mvc.perform(get("/api/saunas/{id}", saunaId)).andExpect(status().isNotFound());
    }

    private long createSauna(String name) throws Exception {
        String res = mvc.perform(post("/api/saunas").contentType(MediaType.APPLICATION_JSON)
                        .content(json(Map.of("name", name, "prefecture", "東京都"))))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = om.readTree(res);
        return node.get("id").asLong();
    }

    private Map<String, Object> visit(long saunaId, int overall) {
        return Map.ofEntries(
                Map.entry("saunaId", saunaId),
                Map.entry("visitedOn", LocalDate.now().toString()),
                Map.entry("saunaTemp", 95),
                Map.entry("waterTemp", 16),
                Map.entry("setCount", 3),
                Map.entry("ratingSauna", 4),
                Map.entry("ratingWater", 5),
                Map.entry("ratingRest", 4),
                Map.entry("ratingFacility", 3),
                Map.entry("ratingTotonoi", 5),
                Map.entry("crowdLevel", 2),
                Map.entry("overall", overall),
                Map.entry("comment", "最高でした")
        );
    }

    private String json(Object o) throws Exception {
        return om.writeValueAsString(o);
    }
}
