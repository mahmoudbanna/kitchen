package com.cloudkitchens;

import com.cloudkitchens.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * Spring Boot CommandLineRunner that delegates to PicoCLI CommandLineRunner.
 */
@Component
public class HarnessRunner implements CommandLineRunner {
    
    private final KitchenService kitchenService;
    private final ChallengeService challengeService;
    private final SimulationService simulationService;
    
    public HarnessRunner(KitchenService kitchenService, ChallengeService challengeService, 
                        SimulationService simulationService) {
        this.kitchenService = kitchenService;
        this.challengeService = challengeService;
        this.simulationService = simulationService;
    }
    
    @Override
    public void run(String... args) throws Exception {
        if (args.length == 0) {
            System.out.println("Kitchen Challenge Server Started");
            System.out.println("Use POST /api/simulate?auth=<token> to run challenge");
            return;
        }
        
        int exitCode = com.cloudkitchens.CommandLineRunner.execute(args, kitchenService, challengeService, simulationService);
        System.exit(exitCode);
    }
}
