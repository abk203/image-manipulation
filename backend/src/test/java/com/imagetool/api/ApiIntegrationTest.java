package com.imagetool.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.imagetool.image.ops.ImageUtils;
import com.imagetool.image.service.ImageCodec;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import java.awt.image.BufferedImage;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Full HTTP round trips against the in-memory ("local") profile. */
@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired MockMvc mvc;
    @Autowired ObjectMapper json;
    @Autowired ImageCodec codec;

    private String register() throws Exception {
        String body = "{\"username\":\"u" + UUID.randomUUID().toString().substring(0, 8) + "\",\"password\":\"password123\"}";
        String res = mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("token").asText();
    }

    private String upload(String token) throws Exception {
        BufferedImage img = ImageUtils.blank(4, 4);
        var file = new MockMultipartFile("file", "test.png", "image/png", codec.encode(img));
        String res = mvc.perform(multipart("/api/images").file(file).header("Authorization", "Bearer " + token))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return json.readTree(res).get("imageId").asText();
    }

    @Test
    void operationsArePublic() throws Exception {
        mvc.perform(get("/api/operations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'dither')]").exists());
    }

    @Test
    void imagesRequireAuthentication() throws Exception {
        mvc.perform(get("/api/images")).andExpect(status().isUnauthorized());
    }

    @Test
    void invalidTokenIsUnauthorized() throws Exception {
        mvc.perform(get("/api/images").header("Authorization", "Bearer nope")).andExpect(status().isUnauthorized());
    }

    @Test
    void registerValidatesInput() throws Exception {
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"a\",\"password\":\"short\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateUsernameConflicts() throws Exception {
        String body = "{\"username\":\"dupe-user\",\"password\":\"password123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isConflict());
    }

    @Test
    void wrongPasswordIsUnauthorized() throws Exception {
        String body = "{\"username\":\"login-user\",\"password\":\"password123\"}";
        mvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body));
        mvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"login-user\",\"password\":\"wrong-password\"}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void uploadPreviewApplyAndDelete() throws Exception {
        String token = register();
        String id = upload(token);
        String auth = "Bearer " + token;

        mvc.perform(get("/api/images").header("Authorization", auth))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].storageKey").doesNotExist());

        mvc.perform(post("/api/images/" + id + "/preview").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operation\":\"invert\"}"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG));

        String applied = mvc.perform(post("/api/images/" + id + "/apply").header("Authorization", auth)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operation\":\"blur\",\"params\":{\"passes\":2}}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        JsonNode node = json.readTree(applied);
        org.junit.jupiter.api.Assertions.assertEquals(id, node.get("parentId").asText());

        mvc.perform(delete("/api/images/" + id).header("Authorization", auth)).andExpect(status().isNoContent());
        mvc.perform(get("/api/images/" + id).header("Authorization", auth)).andExpect(status().isNotFound());
    }

    @Test
    void unknownOperationIsBadRequest() throws Exception {
        String token = register();
        String id = upload(token);
        mvc.perform(post("/api/images/" + id + "/preview").header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"operation\":\"melt\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void otherUsersCannotReadImage() throws Exception {
        String id = upload(register());
        mvc.perform(get("/api/images/" + id + "/content").header("Authorization", "Bearer " + register()))
                .andExpect(status().isNotFound());
    }
}
