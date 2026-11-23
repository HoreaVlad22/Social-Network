package ui;

import domain.entities.User;
import domain.exceptions.RepositoryException;
import domain.exceptions.ValidatorException;
import service.FriendshipService;
import utils.paging.Page;

import java.util.List;
import java.util.Scanner;

/**
 * Console UI for friendship management, including paginated listing of a user's friends.
 */
public class FriendshipUI {
    private final FriendshipService friendshipService;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * Creates a friendship console UI.
     * @param friendshipService the friendship service
     * @param scanner shared console input scanner
     * @param pageSize number of friends displayed per page
     */
    public FriendshipUI(FriendshipService friendshipService, Scanner scanner, int pageSize) {
        this.friendshipService = friendshipService;
        this.scanner = scanner;
        this.pageSize = pageSize;
    }

    /**
     * Runs the friendship management submenu.
     */
    public void run() {
        while (true) {
            System.out.println("\n--- MENIU PRIETENII ---");
            System.out.println("1. Adauga prietenie");
            System.out.println("2. Sterge prietenie");
            System.out.println("3. Afiseaza prietenii unui utilizator");
            System.out.println("4. Afiseaza prietenii unui utilizator pe pagini");
            System.out.println("0. Inapoi");
            System.out.print("Optiune: ");

            String option = scanner.nextLine().trim();
            switch (option) {
                case "1" -> addFriendship();
                case "2" -> removeFriendship();
                case "3" -> showFriends();
                case "4" -> showFriendsPaged();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Optiune invalida!");
            }
        }
    }

    private void addFriendship() {
        try {
            System.out.print("ID utilizator 1: ");
            int id1 = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("ID utilizator 2: ");
            int id2 = Integer.parseInt(scanner.nextLine().trim());

            friendshipService.addFriendship(id1, id2);
            System.out.println("Prietenie adaugata cu succes!");
        } catch (NumberFormatException e) {
            System.out.println("ID-urile trebuie sa fie numere intregi!");
        } catch (ValidatorException | RepositoryException | IllegalArgumentException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void removeFriendship() {
        try {
            System.out.print("ID utilizator 1: ");
            int id1 = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("ID utilizator 2: ");
            int id2 = Integer.parseInt(scanner.nextLine().trim());

            friendshipService.removeFriendship(id1, id2);
            System.out.println("Prietenie stearsa cu succes!");
        } catch (NumberFormatException e) {
            System.out.println("ID-urile trebuie sa fie numere intregi!");
        } catch (RepositoryException | IllegalArgumentException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void showFriends() {
        try {
            System.out.print("ID utilizator: ");
            int userId = Integer.parseInt(scanner.nextLine().trim());
            List<User> friends = friendshipService.getFriendsOfUser(userId);
            if (friends.isEmpty()) {
                System.out.println("Utilizatorul nu are prieteni.");
                return;
            }
            System.out.println("Prietenii utilizatorului " + userId + ":");
            friends.forEach(u ->
                    System.out.println(" - " + u.getId() + " | " + u.getName() + " " + u.getSurname()));
        } catch (NumberFormatException e) {
            System.out.println("ID-ul trebuie sa fie un numar intreg!");
        } catch (RepositoryException | IllegalArgumentException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    /**
     * Displays the friends of a chosen user page by page with forward/backward navigation.
     */
    private void showFriendsPaged() {
        int userId;
        try {
            System.out.print("ID utilizator: ");
            userId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("ID-ul trebuie sa fie un numar intreg!");
            return;
        }

        int currentPage = 0;
        while (true) {
            try {
                Page<User> page = friendshipService.getFriendsOnPage(userId, currentPage, pageSize);
                int totalElements = page.getTotalNumberOfElements();
                int totalPages = (int) Math.ceil((double) totalElements / pageSize);

                if (totalElements == 0) {
                    System.out.println("Utilizatorul nu are prieteni. (Pagina 0 din 0)");
                    return;
                }

                System.out.println("\n--- Prietenii utilizatorului " + userId +
                        " (Pagina " + (currentPage + 1) + " din " + totalPages + ") ---");
                page.getElementsOnPage().forEach(u ->
                        System.out.println(u.getId() + " | " + u.getName() + " " + u.getSurname() + " (" + u.getUsername() + ")"));

                System.out.println("[n] Inainte | [p] Inapoi | [0] Iesire");
                System.out.print("Comanda: ");
                String cmd = scanner.nextLine().trim().toLowerCase();

                if (cmd.equals("n")) {
                    if (currentPage + 1 < totalPages) {
                        currentPage++;
                    } else {
                        System.out.println("Esti deja pe ultima pagina!");
                    }
                } else if (cmd.equals("p")) {
                    if (currentPage > 0) {
                        currentPage--;
                    } else {
                        System.out.println("Esti deja pe prima pagina!");
                    }
                } else if (cmd.equals("0")) {
                    return;
                } else {
                    System.out.println("Comanda invalida!");
                }
            } catch (RepositoryException | IllegalArgumentException | UnsupportedOperationException e) {
                System.out.println("Eroare: " + e.getMessage());
                return;
            }
        }
    }
}