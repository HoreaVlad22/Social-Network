import domain.entities.User;
import domain.entities.UserFriendShip;
import domain.exceptions.RepositoryException;
import domain.validator.FriendshipValidator;
import domain.validator.UserValidator;
import repository.Repository;
import repository.RepositoryFactory;
import service.CommunityService;
import service.FriendshipService;
import service.UserService;
import ui.ConsoleUI;
import utils.Tuple;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Entry point of the Social Network application.
 */
public class Main {
    public static void main(String[] args) {
        String configPath = "src/main/resources/config.properties";

        try {
            Properties props = new Properties();
            try (FileInputStream fis = new FileInputStream(configPath)) {
                props.load(fis);
            }
            int pageSize = Integer.parseInt(props.getProperty("page.size", "2").trim());

            RepositoryFactory factory = new RepositoryFactory(configPath);

            Repository<Integer, User> userRepo = factory.createUserRepository(new UserValidator());
            Repository<Tuple<Integer, Integer>, UserFriendShip> friendRepo = factory.createFriendshipRepository(new FriendshipValidator());

            UserService userService = new UserService(userRepo);
            FriendshipService friendshipService = new FriendshipService(friendRepo, userRepo);
            CommunityService communityService = new CommunityService(userService, friendshipService);

            ConsoleUI ui = new ConsoleUI(userService, friendshipService, communityService, pageSize);
            ui.run();
        } catch (IOException | RepositoryException | IllegalArgumentException e) {
            System.out.println("Eroare la pornire: " + e.getMessage());
        }
    }
}