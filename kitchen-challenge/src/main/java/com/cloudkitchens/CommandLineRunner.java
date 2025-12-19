package com.cloudkitchens;

import com.cloudkitchens.service.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * Command-line interface for kitchen challenge simulations.
 */
@Command(name = "kitchen-challenge", description = "Kitchen Challenge Simulation")
public class CommandLineRunner implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(CommandLineRunner.class);
    
    @Option(names = {"--auth"}, description = "Authentication token", required = true)
    private String auth;
    
    @Option(names = {"--rate"}, description = "Orders per second", defaultValue = "2")
    private int rate;
    
    @Option(names = {"--min-pickup"}, description = "Minimum pickup time in seconds", defaultValue = "4")
    private int minPickup;
    
    @Option(names = {"--max-pickup"}, description = "Maximum pickup time in seconds", defaultValue = "8")
    private int maxPickup;
    
    @Option(names = {"--seed"}, description = "Random seed")
    private Long seed;
    
    private final KitchenService kitchenService;
    private final ChallengeService challengeService;
    private final SimulationService simulationService;
    private final boolean exitOnCompletion;
    
    public CommandLineRunner(KitchenService kitchenService, ChallengeService challengeService, 
                           SimulationService simulationService) {
        this(kitchenService, challengeService, simulationService, true);
    }
    
    public CommandLineRunner(KitchenService kitchenService, ChallengeService challengeService, 
                           SimulationService simulationService, boolean exitOnCompletion) {
        this.kitchenService = kitchenService;
        this.challengeService = challengeService;
        this.simulationService = simulationService;
        this.exitOnCompletion = exitOnCompletion;
    }
    
    @Override
    public void run() {
        try {
            kitchenService.clearActions();
            var problem = challengeService.fetchProblem(auth, seed);
            log.info("Fetched {} orders", problem.orders().size());
            
            simulationService.runSimulation(problem.orders(), rate, minPickup, maxPickup)
                .get(); // Wait for completion
                
            var actions = kitchenService.getActions();
            log.info("Submitting {} actions", actions.size());
            
            String result = challengeService.submitSolution(
                auth, problem.testId(), actions,
                1000000 / rate,
                minPickup * 1000000,
                maxPickup * 1000000
            );
            
            System.out.println("Result: " + result);
            if (exitOnCompletion) {
                System.exit(0);
            }
        } catch (Exception e) {
            log.error("Simulation failed", e);
            if (exitOnCompletion) {
                System.exit(1);
            } else {
                throw new RuntimeException(e);
            }
        }
    }
    
    public static int execute(String[] args, KitchenService kitchenService, 
                             ChallengeService challengeService, SimulationService simulationService) {
        CommandLineRunner runner = new CommandLineRunner(kitchenService, challengeService, simulationService, false);
        return new CommandLine(runner).execute(args);
    }
}
