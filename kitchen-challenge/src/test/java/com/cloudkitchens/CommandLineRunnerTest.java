package com.cloudkitchens;

import com.cloudkitchens.service.*;
import com.cloudkitchens.service.ChallengeService.ProblemResponse;
import com.cloudkitchens.model.Order;
import com.cloudkitchens.model.Action;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import picocli.CommandLine;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class CommandLineRunnerTest {

    @Mock
    private KitchenService kitchenService;
    
    @Mock
    private ChallengeService challengeService;
    
    @Mock
    private SimulationService simulationService;
    
    private CommandLineRunner runner;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        runner = new CommandLineRunner(kitchenService, challengeService, simulationService, false);
    }

    @Test
    void testSuccessfulExecution() {
        // Arrange
        List<Order> orders = List.of(new Order("order1", "Pizza", Order.Temperature.hot, 120, 15.99));
        ProblemResponse problem = new ProblemResponse(orders, "test-id");
        List<Action> actions = List.of(new Action(1000000L, "order1", "place", "heater"));
        
        when(challengeService.fetchProblem("token", null)).thenReturn(problem);
        when(simulationService.runSimulation(orders, 2, 4, 8))
            .thenReturn(CompletableFuture.completedFuture(null));
        when(kitchenService.getActions()).thenReturn(actions);
        when(challengeService.submitSolution("token", "test-id", actions, 500000, 4000000, 8000000))
            .thenReturn("SUCCESS");

        // Act & Assert
        assertDoesNotThrow(() -> {
            CommandLine cmd = new CommandLine(runner);
            int exitCode = cmd.execute("--auth", "token");
            assertEquals(0, exitCode);
        });

        verify(kitchenService).clearActions();
        verify(challengeService).fetchProblem("token", null);
        verify(simulationService).runSimulation(orders, 2, 4, 8);
    }

    @Test
    void testMissingAuthToken() {
        CommandLine cmd = new CommandLine(runner);
        int exitCode = cmd.execute("--rate", "3");
        assertEquals(2, exitCode);
    }

    @Test
    void testCustomParameters() {
        List<Order> orders = List.of();
        ProblemResponse problem = new ProblemResponse(orders, "test-id");
        
        when(challengeService.fetchProblem("token", 12345L)).thenReturn(problem);
        when(simulationService.runSimulation(orders, 5, 2, 10))
            .thenReturn(CompletableFuture.completedFuture(null));
        when(kitchenService.getActions()).thenReturn(List.of());
        when(challengeService.submitSolution(anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt()))
            .thenReturn("SUCCESS");

        CommandLine cmd = new CommandLine(runner);
        int exitCode = cmd.execute("--auth", "token", "--rate", "5", 
            "--min-pickup", "2", "--max-pickup", "10", "--seed", "12345");
        
        assertEquals(0, exitCode);
        verify(challengeService).fetchProblem("token", 12345L);
        verify(simulationService).runSimulation(orders, 5, 2, 10);
    }

    @Test
    void testExecuteStaticMethod() {
        List<Order> orders = List.of();
        ProblemResponse problem = new ProblemResponse(orders, "test-id");
        
        when(challengeService.fetchProblem("token", null)).thenReturn(problem);
        when(simulationService.runSimulation(orders, 2, 4, 8))
            .thenReturn(CompletableFuture.completedFuture(null));
        when(kitchenService.getActions()).thenReturn(List.of());
        when(challengeService.submitSolution(anyString(), anyString(), anyList(), anyInt(), anyInt(), anyInt()))
            .thenReturn("SUCCESS");

        int exitCode = CommandLineRunner.execute(
            new String[]{"--auth", "token"}, 
            kitchenService, challengeService, simulationService
        );
        
        assertEquals(0, exitCode);
    }
}
