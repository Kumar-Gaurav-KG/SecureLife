package com.securelife.SecureLife.console;

import com.securelife.SecureLife.entity.Claim;
import com.securelife.SecureLife.entity.ClaimStatusHistory;
import com.securelife.SecureLife.entity.Policy;
import com.securelife.SecureLife.enums.InsuranceType;
import com.securelife.SecureLife.service.PolicyService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.securelife.SecureLife.service.ClaimService;
import com.securelife.SecureLife.enums.ClaimStatus;
import com.securelife.SecureLife.repository.ClaimRepository;
import org.yaml.snakeyaml.tokens.ScalarToken;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Scanner;


@Component
public class ConsoleApplication implements CommandLineRunner {

    private final Scanner scanner = new Scanner(System.in);

    private final ClaimService claimService;
    private final PolicyService policyService;


    public ConsoleApplication(ClaimService claimService, PolicyService policyService) {
        this.claimService = claimService;
        this.policyService = policyService;
    }

    @Override
    public void run(String... args) {

        boolean running = true;

        while (running) {

            System.out.println("\n=================================================");
            System.out.println("        SECURELIFE CLAIM MANAGEMENT");
            System.out.println("\n=================================================");
            System.out.println("1. Register Policy");
            System.out.println("2. View Policy");
            System.out.println("3. Submit Claim");
            System.out.println("4. Search Claim");
            System.out.println("5. Filter Claims");
            System.out.println("6. Update Claim Status");
            System.out.println("7. View Claim History");
            System.out.println("8. Operational Reports");
            System.out.println("0. Exit");
            System.out.print("Enter your choice: ");


            String choice = scanner.nextLine();


            switch (choice) {
                case "1" -> {
                    try {
                        Policy policy = new Policy();

                        System.out.println("Enter Policy Number: ");
                        policy.setPolicyNumber(scanner.nextLine());

                        System.out.println("Enter Customer Name: ");
                        policy.setCustomerName(scanner.nextLine());

                        System.out.println("Select Insurance Type:");
                        System.out.println("1. MOTOR");
                        System.out.println("2. HEALTH");

                        String insuranceType = scanner.nextLine();

                        if (insuranceType.equals("1")) {
                            policy.setInsuranceType(InsuranceType.MOTOR);
                        } else if (insuranceType.equals("2")) {
                            policy.setInsuranceType(InsuranceType.HEALTH);
                        } else {
                            throw new IllegalArgumentException("Invalid insurance type");
                        }

                        System.out.println("Enter Start Date (yyyy-MM-dd HH:mm): ");
                        policy.setStartDate(
                                LocalDateTime.parse(
                                        scanner.nextLine(),
                                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                                )
                        );

                        System.out.print("Enter End Date (yyyy-MM-dd HH:mm): ");
                        policy.setEndDate(
                                LocalDateTime.parse(
                                        scanner.nextLine(),
                                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                                )
                        );

                        System.out.print("Enter Premium Amount: ");
                        policy.setPremiumAmount(new BigDecimal(scanner.nextLine()));

                        System.out.print("Enter Coverage Amount: ");
                        policy.setCoverageAmount(new BigDecimal(scanner.nextLine()));

                        Policy savedPolicy = policyService.registerPolicy(policy);

                        System.out.println("Policy registered successfully!");
                        System.out.println("Generated Policy ID: " + savedPolicy.getPolicyId());

                    } catch (Exception e) {
                        System.out.println("Error registering policy: " + e.getMessage());
                    }
                }
                case "2" -> {
                    try {
                        System.out.println("Enter policy Id: ");
                        Long policyId = Long.parseLong(scanner.nextLine());

                        Policy policy = policyService.getPolicyById(policyId);

                        System.out.println("\n--- POLICY DETAILS ---");
                        System.out.println("Policy ID: " + policy.getPolicyId());
                        System.out.println("Insurance Type: " + policy.getInsuranceType());
                        System.out.println("Start Date (yyyy-MM-dd HH:mm): " + policy.getStartDate());
                        System.out.println("End Date (yyyy-MM-dd HH:mm): " + policy.getEndDate());
                        System.out.println("Premium Amount: " + policy.getPremiumAmount());
                        System.out.println("Coverage Amount: " + policy.getCoverageAmount());

                    } catch (Exception e) {
                        System.out.println("Error registering policy: " + e.getMessage());
                    }
                }
                case "3" -> {
                    try {
                        System.out.println("Enter policy Id: ");
                        Long policyId = Long.parseLong(scanner.nextLine());

                        Claim claim = new Claim();

                        claim.setIncidentDate(
                                readDateTime("Enter Incident Date (yyyy-MM-dd HH:mm): ")
                        );
                        System.out.println("Enter Claim Amount: ");
                        claim.setClaimAmount(new BigDecimal(scanner.nextLine()));

                        System.out.println("Enter Claim Reason: ");
                        claim.setClaimReason(scanner.nextLine());

                        System.out.println("Enter Description: ");
                        claim.setDescription(scanner.nextLine());

                        Claim savedClaim = claimService.submitClaim(policyId, claim);

                        System.out.println("\n Claim submitted successfully!");
                        System.out.println("Claim ID: " + savedClaim.getClaimId());
                        System.out.println("Claim Reference: " + savedClaim.getClaimReference());
                        System.out.println("Status: " + savedClaim.getStatus());
                    } catch (Exception e) {
                        System.out.println("Error submitting claim: " + e.getMessage());
                    }
                }
                case "4" -> {
                    try {
                        System.out.println("Enter Claim Reference Id: ");
                        String claimReference = scanner.nextLine();

                        Claim claim = claimService.getClaimByReference(claimReference);

                        System.out.println("\n===== CLAIM DETAILS =====");
                        System.out.println("Claim ID: " + claim.getClaimId());
                        System.out.println("Claim Reference: " + claim.getClaimReference());
                        System.out.println("Policy Number: " + claim.getPolicy().getPolicyNumber());
                        System.out.println("Customer Name: " + claim.getPolicy().getCustomerName());
                        System.out.println("Insurance Type: " + claim.getPolicy().getInsuranceType());
                        System.out.println("Incident Date: " + claim.getIncidentDate());
                        System.out.println("Submitted At: " + claim.getSubmittedAt());
                        System.out.println("Claim Amount: " + claim.getClaimAmount());
                        System.out.println("Claim Reason: " + claim.getClaimReason());
                        System.out.println("Description: " + claim.getDescription());
                        System.out.println("Status: " + claim.getStatus());

                    } catch (RuntimeException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }
                case "5" -> {
                    try {
                        System.out.print("Enter Policy Number (press Enter to skip): ");
                        String policyNumber = scanner.nextLine();
                        if (policyNumber.isBlank()) policyNumber = null;

                        System.out.print("Enter Claim Status (SUBMITTED, UNDER_REVIEW, APPROVED, REJECTED, SETTLED; press Enter to skip): ");
                        String statusInput = scanner.nextLine();
                        ClaimStatus status = statusInput.isBlank()
                                ? null : ClaimStatus.valueOf(statusInput.trim().toUpperCase());

                        System.out.print("Enter Insurance Type (MOTOR, HEALTH; press Enter to skip): ");
                        String typeInput = scanner.nextLine();
                        InsuranceType insuranceType = typeInput.isBlank()
                                ? null : InsuranceType.valueOf(typeInput.trim().toUpperCase());

                        System.out.print("Enter Start Date (yyyy-MM-dd HH:mm; press Enter to skip): ");
                        String startInput = scanner.nextLine();
                        LocalDateTime startDate = startInput.isBlank()
                                ? null : LocalDateTime.parse(startInput, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

                        System.out.print("Enter End Date (yyyy-MM-dd HH:mm; press Enter to skip): ");
                        String endInput = scanner.nextLine();
                        LocalDateTime endDate = endInput.isBlank()
                                ? null : LocalDateTime.parse(endInput, DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));

                        System.out.print("Sort By (submittedAt / claimAmount; press Enter for default): ");
                        String sortBy = scanner.nextLine();
                        if (sortBy.isBlank()) sortBy = null;

                        System.out.print("Sort Direction (ASC / DESC; press Enter for default): ");
                        String sortDirection = scanner.nextLine();
                        if (sortDirection.isBlank()) sortDirection = null;

                        List<Claim> claims = claimService.getClaims(
                                policyNumber, status, insuranceType,
                                startDate, endDate, sortBy, sortDirection
                        );

                        if (claims.isEmpty()) {
                            System.out.println("No claims found matching your filters.");
                        } else {
                            System.out.println("\n===== FILTERED CLAIMS =====");

                            for (Claim claim : claims) {
                                System.out.println(
                                        "ID: " + claim.getClaimId()
                                                + " | Reference: " + claim.getClaimReference()
                                                + " | Policy: " + claim.getPolicy().getPolicyNumber()
                                                + " | Amount: " + claim.getClaimAmount()
                                                + " | Status: " + claim.getStatus()
                                                + " | Submitted: " + claim.getSubmittedAt()
                                );
                            }

                            System.out.println("Total matching claims: " + claims.size());
                        }

                    } catch (RuntimeException e) {
                        System.out.println("Error filtering claims: " + e.getMessage());
                    }
                }
                case "6" -> {
                    System.out.println("Enter Claim ID: ");
                    Long claimId = Long.parseLong(scanner.nextLine());

                    System.out.println("Enter new status (UNDER_REVIEW, APPROVED, REJECTED, SETTLED): ");
                    ClaimStatus newStatus = ClaimStatus.valueOf(scanner.nextLine().trim().toUpperCase());

                    try {
                        claimService.updateClaimStatus(claimId, newStatus);
                        System.out.println("Claim status updated successfully!");
                    } catch (RuntimeException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }
                case "7" -> {
                    System.out.println("Enter Claim ID: ");
                    Long claimId = Long.parseLong(scanner.nextLine());

                    try {
                        List<ClaimStatusHistory> history = claimService.getClaimHistory(claimId);

                        if (history.isEmpty()) {
                            System.out.println("No history found for this claim.");
                        } else {
                            System.out.println("\n--- Claim Status History ---");

                            for (ClaimStatusHistory record : history) {
                                System.out.println("Old Status: " + record.getOldStatus());
                                System.out.println("New Status: " + record.getNewStatus());
                                System.out.println("Changed At: " + record.getChangedAt());
                                System.out.println("Note: " + record.getNote());
                                System.out.println("--------------------------------------");
                            }
                        }
                    } catch (RuntimeException e) {
                        System.out.println("Error: " + e.getMessage());
                    }
                }
                case "8" -> {
                    long totalClaims = claimService.getTotalClaims();

                    System.out.println("\n===== OPERATIONAL REPORTS =====");
                    System.out.println("Total number of claims: " + totalClaims);

                    BigDecimal totalClaimedAmount = claimService.getTotalClaimedAmount();

                    System.out.println("Total claimed amount: ₹" + totalClaimedAmount);

                    Map<ClaimStatus, Long> claimsByStatus = claimService.getClaimCountByStatus();

                    System.out.println("\n--- Claims By Status ---");

                    for  (Map.Entry<ClaimStatus, Long> entry : claimsByStatus.entrySet()) {
                        System.out.println(entry.getKey() + ": " + entry.getValue());
                    }

                    List<Object[]> topPolicies = claimService.getTop3PoliciesByClaimCount();

                    System.out.println("\n--- Top 3 Policies by Claim Count ---");

                    for (Object[] row: topPolicies) {
                        System.out.println("Policy: " + row[0] + " | Claims: " + row[1]);
                    }
                }
                case "0" -> {
                    running = false;
                    System.out.println("Thank you for using SecureLife!");
                }
                default -> System.out.println("Invalid choice. Try again.");

        }
    }
}

    private LocalDateTime readDateTime(String message) {
        while (true) {
            System.out.print(message);
            String input = scanner.nextLine().trim();

            try {
                return LocalDateTime.parse(
                        input,
                        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")
                );
            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date format. Please use yyyy-MM-dd HH:mm."
                );
            }
        }
    }
}
