package com.example.MyWebservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class SecuredControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    // Simulate a user with "USER" role authenticated
    @WithMockUser(username = "testuser", roles = {"USER"})
    public void givenUserRole_whenAccessSecuredEndpoint_thenOk() throws Exception {
        mockMvc.perform(get("/secured/user-info"))
                .andExpect(status().isOk());
    }

    @Test
    // Simulate an anonymous user, should be redirected for login
    public void givenAnonymousUser_whenAccessSecuredEndpoint_thenRedirect() throws Exception {
        mockMvc.perform(get("/secured/user-info"))
                .andExpect(status().isUnauthorized()); // Or is(302) depending on config
    }
}
