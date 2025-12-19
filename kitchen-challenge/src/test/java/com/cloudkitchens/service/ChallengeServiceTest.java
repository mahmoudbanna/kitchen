package com.cloudkitchens.service;

import com.cloudkitchens.model.Action;
import com.cloudkitchens.model.Order;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
class ChallengeServiceTest {

    private ChallengeService challengeService;
    private MockWebServer mockWebServer;

    @BeforeEach
    void setUp() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
        
        challengeService = new ChallengeService();
        WebClient webClient = WebClient.builder()
            .baseUrl(mockWebServer.url("/").toString())
            .build();
        ReflectionTestUtils.setField(challengeService, "webClient", webClient);
    }

    @AfterEach
    void tearDown() throws IOException {
        mockWebServer.shutdown();
    }

    @Test
    void shouldFetchProblemSuccessfully() {
        mockWebServer.enqueue(new MockResponse()
            .setBody("[{\"id\":\"test1\",\"name\":\"Pizza\",\"temperature\":\"hot\",\"freshnessDuration\":120,\"price\":15.99}]")
            .addHeader("x-test-id", "test-123")
            .addHeader("Content-Type", "application/json"));

        var result = challengeService.fetchProblem("valid-token", null);

        assertEquals("test-123", result.testId());
        assertEquals(1, result.orders().size());
        assertEquals("test1", result.orders().get(0).getId());
    }

    @Test
    void shouldSubmitSolutionSuccessfully() {
        mockWebServer.enqueue(new MockResponse()
            .setBody("Success")
            .addHeader("Content-Type", "text/plain"));

        List<Action> actions = List.of(new Action(System.currentTimeMillis(), "test1", "place", "heater"));
        String result = challengeService.submitSolution("valid-token", "test-123", actions, 500000, 4000000, 8000000);

        assertEquals("Success", result);
    }

    @Test
    void shouldHaveRetryAnnotations() throws NoSuchMethodException {
        // Verify retry annotations are present
        var fetchMethod = challengeService.getClass().getMethod("fetchProblem", String.class, Long.class);
        var submitMethod = challengeService.getClass().getMethod("submitSolution", String.class, String.class, List.class, int.class, int.class, int.class);
        
        assertTrue(fetchMethod.isAnnotationPresent(org.springframework.retry.annotation.Retryable.class));
        assertTrue(submitMethod.isAnnotationPresent(org.springframework.retry.annotation.Retryable.class));
    }
}
