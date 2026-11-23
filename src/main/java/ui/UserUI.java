package ui;

import domain.entities.User;
import domain.exceptions.RepositoryException;
import domain.exceptions.ValidatorException;
import service.UserService;
import utils.paging.Page;

import java.util.List;
import java.util.Scanner;

/**
 * Console UI for user management, including paginated listing.
 */
public class UserUI {
    private final UserService userService;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * Creates a user console UI.
     * @param userService the user service
     * @param scanner shared console input scanner
     * @param pageSize number of users displayed per page
     */
    public UserUI(UserService userService, Scanner scanner, int pageSize) {
        this.userService = userService;
        this.scanner = scanner;
        this.pageSize = pageSize;
    }

    /**
     * Runs the user management submenu.
     */
    public void run() {
        while (true) {
            System.out.println("\n--- MENIU UTILIZATORI ---");
            System.out.println("1. Adauga utilizator");
            System.out.println("2. Sterge utilizator");
            System.out.println("3. Afiseaza toti utilizatorii (sortati)");
            System.out.println("4. Afiseaza utilizatorii pe pagini");
            System.out.println("0. Inapoi");
            System.out.print("Optiune: ");

            String option = scanner.nextLine().trim();
            switch (option) {
                case "1" -> addUser();
                case "2" -> deleteUser();
                case "3" -> showAllUsers();
                case "4" -> showUsersPaged();
                case "0" -> {
                    return;
                }
                default -> System.out.println("Optiune invalida!");
            }
        }
    }

    private void addUser() {
        try {
            System.out.print("Nume: ");
            String name = scanner.nextLine();
            System.out.print("Prenume: ");
            String surname = scanner.nextLine();
            System.out.print("Username: ");
            String username = scanner.nextLine();
            System.out.print("Parola: ");
            String password = scanner.nextLine();

            User added = userService.addUser(name, surname, username, password);
            System.out.println("Adaugat cu succes! ID generat: " + added.getId());
        } catch (ValidatorException | RepositoryException | IllegalArgumentException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void deleteUser() {
        try {
            System.out.print("ID utilizator de sters: ");
            int id = Integer.parseInt(scanner.nextLine().trim());
            userService.removeUser(id);
            System.out.println("Utilizator sters cu succes!");
        } catch (NumberFormatException e) {
            System.out.println("ID-ul trebuie sa fie un numar intreg!");
        } catch (RepositoryException | IllegalArgumentException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    private void showAllUsers() {
        try {
            List<User> users = userService.getAllUsersSorted();
            if (users.isEmpty()) {
                System.out.println("Nu exista utilizatori.");
                return;
            }
            users.forEach(u ->
                    System.out.println(u.getId() + " | " + u.getName() + " " + u.getSurname() + " (" + u.getUsername() + ")"));
        } catch (RepositoryException e) {
            System.out.println("Eroare: " + e.getMessage());
        }
    }

    /**
     * Displays users page by page with forward/backward navigation.
     */
    private void showUsersPaged() {
        int currentPage = 0;
        while (true) {
            try {
                Page<User> page = userService.getUsersOnPage(currentPage, pageSize);
                int totalElements = page.getTotalNumberOfElements();
                int totalPages = (int) Math.ceil((double) totalElements / pageSize);

                if (totalElements == 0) {
                    System.out.println("Nu exista utilizatori de afisat. (Pagina 0 din 0)");
                    return;
                }

                System.out.println("\n--- Utilizatori (Pagina " + (currentPage + 1) + " din " + totalPages + ") ---");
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