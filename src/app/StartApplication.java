package app;

import domain.Prietenie;
import domain.Tuple;
import domain.Utilizator;
import domain.UtilizatorValidator;
import domain.Validator;
import exceptions.RepositoryException;
import exceptions.ValidationException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import repository.Repository;
import repository.RepositoryFactory;
import service.CererePrietenieService;
import service.PrietenieService;
import service.UtilizatorService;
import service.ReportService;

/** JavaFX entry point for the social-network application. */
public class StartApplication extends Application {
    /**
     * Initializes and displays the application window.
     *
     * @param stage the primary JavaFX stage
     * @throws Exception if the view or a repository cannot be initialized
     */
    @Override
    public void start(Stage stage) throws Exception {
        Validator<Utilizator> userValidator = new UtilizatorValidator()
                .andThen(utilizator -> {
                    if (utilizator.getNume() != null
                            && utilizator.getNume().equals(utilizator.getPrenume())) {
                        throw new ValidationException(
                                "The last name and first name cannot be identical!");
                    }
                });
        Validator<Prietenie> friendshipValidator = prietenie -> {
            if (prietenie.getId() == null || prietenie.getId().getFirst() == null
                    || prietenie.getId().getSecond() == null) {
                throw new ValidationException("The friendship users cannot be null!");
            }
            if (prietenie.getId().getFirst().equals(prietenie.getId().getSecond())) {
                throw new ValidationException("A user cannot be friends with themselves!");
            }
            if (prietenie.getData() == null) {
                throw new ValidationException("The friendship date cannot be null!");
            }
        };

        RepositoryFactory factory = new RepositoryFactory();
        Repository<Long, Utilizator> users =
                factory.createUtilizatorRepository(userValidator);
        Repository<Tuple<Long, Long>, Prietenie> friendships =
                factory.createPrietenieRepository(friendshipValidator, users);
        factory.initializeFriendships(users, friendships);

        PrietenieService friendshipService = new PrietenieService(users, friendships);
        UtilizatorService userService = new UtilizatorService(users, friendshipService);
        Validator<domain.CererePrietenie> requestValidator = request -> {
            if (request.getFromId() == null || request.getToId() == null) {
                throw new ValidationException("Both request users are required!");
            }
            if (request.getFromId().equals(request.getToId())) {
                throw new ValidationException("A user cannot request themselves!");
            }
            if (request.getStatus() == null || request.getDate() == null) {
                throw new ValidationException("The request status and date are required!");
            }
        };
        Repository<Long, domain.CererePrietenie> requests =
                factory.createCererePrietenieRepository(requestValidator);
        CererePrietenieService requestService =
                new CererePrietenieService(users, requests, friendshipService);
        ReportService reportService =
                new ReportService(users, friendships, requests);

        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/controller/social-network-view.fxml"));
        stage.setScene(new Scene(loader.load()));
        stage.setTitle("Social Network");
        controller.SocialNetworkController controller = loader.getController();
        controller.setServices(userService, friendshipService, requestService,
                reportService, factory.getPageSize());
        stage.show();
    }
}
