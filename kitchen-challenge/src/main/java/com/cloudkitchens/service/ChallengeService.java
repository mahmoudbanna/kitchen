package com.cloudkitchens.service;

import com.cloudkitchens.model.Action;
import com.cloudkitchens.model.Order;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientException;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import java.time.Duration;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

@Service
public class ChallengeService {
    private final WebClient webClient;
    
    public ChallengeService() {
        this.webClient = WebClient.builder()
            .baseUrl("https://api.cloudkitchens.com/interview/challenge")
            .build();
    }
    
    public record ProblemResponse(List<Order> orders, String testId) {}
    
    /**
     * Fetches a new problem from the CloudKitchens challenge API.
     * Retries up to 3 times on failure with 1-second delay.
     * 
     * @param authToken authentication token for API access
     * @param seed optional seed for deterministic order generation
     * @return problem response containing orders and test ID
     */
    @Retryable(retryFor = {WebClientException.class, WebClientResponseException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public ProblemResponse fetchProblem(String authToken, Long seed) {
        var response = webClient.get()
            .uri(uriBuilder -> {
                var builder = uriBuilder.path("/new").queryParam("auth", authToken);
                if (seed != null) builder.queryParam("seed", seed);
                return builder.build();
            })
            .retrieve()
            .toEntity(Order[].class)
            .timeout(Duration.ofSeconds(30))
            .block();
        
        String testId = response.getHeaders().getFirst("x-test-id");
        return new ProblemResponse(Arrays.asList(response.getBody()), testId);
    }
    
    /**
     * Submits a solution to the CloudKitchens challenge API.
     * Retries up to 3 times on failure with 1-second delay.
     * 
     * @param authToken authentication token for API access
     * @param testId test ID from the problem response
     * @param actions list of kitchen actions performed
     * @param rate order processing rate in microseconds
     * @param minPickup minimum pickup time in microseconds
     * @param maxPickup maximum pickup time in microseconds
     * @return submission result from the API
     */
    @Retryable(retryFor = {WebClientException.class, WebClientResponseException.class}, maxAttempts = 3, backoff = @Backoff(delay = 1000))
    public String submitSolution(String authToken, String testId, List<Action> actions, 
                                int rate, int minPickup, int maxPickup) {
        var solution = Map.of(
            "options", Map.of(
                "rate", rate,
                "min", minPickup,
                "max", maxPickup
            ),
            "actions", actions
        );
        
        return webClient.post()
            .uri(uriBuilder -> uriBuilder.path("/solve").queryParam("auth", authToken).build())
            .header("x-test-id", testId)
            .bodyValue(solution)
            .retrieve()
            .bodyToMono(String.class)
            .timeout(Duration.ofSeconds(30))
            .block();
    }
}
