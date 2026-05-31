package SpringBootBE.BackEnd;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import static org.mockito.Mockito.when;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import SpringBootBE.BackEnd.Service.CourseService;
import SpringBootBE.BackEnd.config.JwtTokenService;
import SpringBootBE.BackEnd.config.SecurityConfig;
import SpringBootBE.BackEnd.controller.CourseController;

@WebMvcTest(controllers = CourseController.class)
@Import({SecurityConfig.class, SecurityConfigIntegrationTest.TestConfig.class})
@AutoConfigureMockMvc(addFilters = true)
class SecurityConfigIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtTokenService jwtTokenService;

    @Autowired
    private CourseService courseService;

    @Test
    void studentShouldGetForbiddenWhenPostingCourse() throws Exception {
        JwtTokenService.AuthPrincipal principal = new JwtTokenService.AuthPrincipal(
                6,
                "api.student@example.com",
                "Student",
                "student",
                Instant.now().plusSeconds(3600).getEpochSecond()
        );

        when(jwtTokenService.parseAuthorizationHeader("Bearer valid-token"))
                .thenReturn(principal);

        String payload = "{\"price\":123000,\"description\":\"Should be forbidden\",\"courseName\":\"Forbidden Course\",\"image\":\"src/assets/img/forbidden.png\",\"category\":{\"id\":7}}";

        mockMvc.perform(post("/api/courses")
                .header("Authorization", "Bearer valid-token")
                .contentType(MediaType.APPLICATION_JSON)
                .content(payload))
                .andExpect(status().isForbidden());
    }

    @Configuration
    static class TestConfig {
        @Bean
        public JwtTokenService jwtTokenService() {
            return Mockito.mock(JwtTokenService.class);
        }

        @Bean
        public CourseService courseService() {
            return Mockito.mock(CourseService.class);
        }
    }
}
