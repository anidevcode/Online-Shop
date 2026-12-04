package com.example.shop;

import com.example.shop.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestBuilders.formLogin;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.authenticated;
import static org.springframework.security.test.web.servlet.response.SecurityMockMvcResultMatchers.unauthenticated;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ShopApplicationTests {

    @Autowired MockMvc mvc;
    @Autowired UserRepository users;

    @Test
    void loginAndRegisterPagesArePublic() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/register")).andExpect(status().isOk());
    }

    @Test
    void homeRequiresLogin() throws Exception {
        mvc.perform(get("/")).andExpect(status().is3xxRedirection())
           .andExpect(redirectedUrlPattern("**/login"));
    }

    @Test
    void registerThenLogin() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("fullName", "Test User")
                .param("email", "Test@Example.com")
                .param("password", "secret123")
                .param("confirmPassword", "secret123"))
           .andExpect(redirectedUrl("/login"))
           .andExpect(flash().attributeExists("success"));

        var saved = users.findByEmailIgnoreCase("test@example.com").orElseThrow();
        assertThat(saved.getPassword()).isNotEqualTo("secret123"); // stored hashed

        mvc.perform(formLogin("/login").userParameter("email").user("test@example.com").password("secret123"))
           .andExpect(authenticated())
           .andExpect(redirectedUrl("/"));
    }

    @Test
    void wrongPasswordIsRejected() throws Exception {
        mvc.perform(formLogin("/login").userParameter("email").user("nobody@example.com").password("bad"))
           .andExpect(unauthenticated())
           .andExpect(redirectedUrl("/login?error"));
    }

    @Test
    void mismatchedPasswordsAreRejected() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("fullName", "X").param("email", "x@example.com")
                .param("password", "secret123").param("confirmPassword", "other123"))
           .andExpect(status().isOk())
           .andExpect(model().attributeHasFieldErrors("form", "confirmPassword"));
    }

    @Test
    void invalidFieldsAreRejected() throws Exception {
        mvc.perform(post("/register").with(csrf())
                .param("fullName", "").param("email", "not-an-email")
                .param("password", "123").param("confirmPassword", "123"))
           .andExpect(status().isOk())
           .andExpect(model().attributeHasFieldErrors("form", "fullName", "email", "password"));
    }

    @Test
    void duplicateEmailIsRejected() throws Exception {
        for (int i = 0; i < 2; i++) {
            var result = mvc.perform(post("/register").with(csrf())
                    .param("fullName", "Dup").param("email", "dup@example.com")
                    .param("password", "secret123").param("confirmPassword", "secret123"));
            if (i == 1) result.andExpect(model().attributeHasFieldErrors("form", "email"));
        }
    }
}
