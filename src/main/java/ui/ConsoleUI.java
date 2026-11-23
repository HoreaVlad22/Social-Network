package ui;

import domain.exceptions.RepositoryException;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;

import java.util.List;
import java.util.Scanner;

public class ConsoleUI {
    private final UserUI userUI;
    private final FriendshipUI friendshipUI;
    private final CommunityService communityService;
    private final Scanner scanner;

    public ConsoleUI(UserService uServ, FriendshipService fServ, CommunityService cServ, int pageSize) {
        this.scanner = new Scanner(System.in);
        this.userUI = new UserUI(uServ, scanner, pageSize);
        this.friendshipUI = new FriendshipUI(fServ, scanner, pageSize);
        this.communityService = cServ;
    }

    public void run() {
        while (true) {
            System.out.println("\n=== SOCIAL NETWORK ===");
            System.out.println("1. Utilizatori | 2. Prietenii | 3. Nr. comunitati | 4. Cea mai sociabila comunitate | 0. Iesire");
            System.out.print("Alege: ");
            switch (scanner.nextLine().trim()) {
                case "1":
                    userUI.run();
                    break;
                case "2":
                    friendshipUI.run();
                    break;
                case "3":
                    showCommunitiesCount();
                    break;
                case "4":
                    showMostSociable();
                    break;
                case "0":
                    return;
                default:
                    System.out.println("Optiune invalida!");
                    break;
            }
        }
    }

    private void showCommunitiesCount() {
        try {
            System.out.println("Numar de comunitati: " + communityService.getNumberOfCommunities());
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void showMostSociable() {
        try {
            List<Integer> community = communityService.getMostSociableCommunity();
            if (community.isEmpty()) {
                System.out.println("Nu exista utilizatori.");
                return;
            }
            System.out.println("Cea mai sociabila comunitate (ID-uri): " + community);
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }
}