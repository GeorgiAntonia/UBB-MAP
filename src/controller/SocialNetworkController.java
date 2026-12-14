package controller;

import domain.CererePrietenie;
import domain.StatusCererePrietenie;
import domain.Utilizator;
import exceptions.RepositoryException;
import exceptions.ServiceException;
import exceptions.ValidationException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;
import service.CererePrietenieService;
import service.PrietenieService;
import service.ReportService;
import service.UtilizatorService;
import util.MessageAlert;
import util.observer.EntityChangeEvent;
import util.observer.Observer;
import util.paging.Page;
import util.paging.Pageable;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/** Main JavaFX controller for users, friends and friendship requests. */
public class SocialNetworkController
        implements Observer<EntityChangeEvent<?>> {
    private static final DateTimeFormatter BIRTHDAY_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy");

    @FXML private TableView<Utilizator> userTable;
    @FXML private TableColumn<Utilizator, Long> userIdColumn;
    @FXML private TableColumn<Utilizator, String> lastNameColumn;
    @FXML private TableColumn<Utilizator, String> firstNameColumn;
    @FXML private TableColumn<Utilizator, String> birthdayColumn;
    @FXML private Label userPageLabel;
    @FXML private Button prevUserButton;
    @FXML private Button nextUserButton;
    @FXML private Button editUserButton;
    @FXML private Button deleteUserButton;

    @FXML private TableView<Utilizator> friendTable;
    @FXML private TableColumn<Utilizator, Long> friendIdColumn;
    @FXML private TableColumn<Utilizator, String> friendLastNameColumn;
    @FXML private TableColumn<Utilizator, String> friendFirstNameColumn;
    @FXML private Label friendPageLabel;
    @FXML private Button prevFriendButton;
    @FXML private Button nextFriendButton;

    @FXML private TableView<CererePrietenie> requestTable;
    @FXML private TableColumn<CererePrietenie, Long> requestIdColumn;
    @FXML private TableColumn<CererePrietenie, Long> fromColumn;
    @FXML private TableColumn<CererePrietenie, Long> toColumn;
    @FXML private TableColumn<CererePrietenie, StatusCererePrietenie> statusColumn;
    @FXML private TextField inviteToField;
    @FXML private Label requestPageLabel;
    @FXML private Button prevRequestButton;
    @FXML private Button nextRequestButton;

    private UtilizatorService userService;
    private PrietenieService friendshipService;
    private CererePrietenieService requestService;
    private ReportService reportService;
    private int pageSize = 5;
    private int userPage;
    private int friendPage;
    private int requestPage;
    private final ObservableList<Utilizator> users = FXCollections.observableArrayList();
    private final ObservableList<Utilizator> friends = FXCollections.observableArrayList();
    private final ObservableList<CererePrietenie> requests = FXCollections.observableArrayList();

    @FXML
    private void initialize() {
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        lastNameColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        firstNameColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        birthdayColumn.setCellValueFactory(cell -> {
            LocalDate birthday = cell.getValue().getBirthday();
            return new SimpleStringProperty(
                    birthday != null ? birthday.format(BIRTHDAY_FORMAT) : "");
        });

        friendIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        friendLastNameColumn.setCellValueFactory(new PropertyValueFactory<>("nume"));
        friendFirstNameColumn.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        requestIdColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        fromColumn.setCellValueFactory(new PropertyValueFactory<>("fromId"));
        toColumn.setCellValueFactory(new PropertyValueFactory<>("toId"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));

        userTable.setItems(users);
        friendTable.setItems(friends);
        requestTable.setItems(requests);

        var noSelection = userTable.getSelectionModel().selectedItemProperty().isNull();
        editUserButton.disableProperty().bind(noSelection);
        deleteUserButton.disableProperty().bind(noSelection);

        userTable.getSelectionModel().selectedItemProperty()
                .addListener((observable, oldValue, newValue) -> {
                    friendPage = 0;
                    requestPage = 0;
                    loadFriends();
                    loadRequests();
                });
    }

    /**
     * Configures the services and page size used by the controller.
     *
     * @param userService the service used for user operations
     * @param friendshipService the service used for friendship operations
     * @param requestService the service used for friendship requests
     * @param reportService the service used for reports
     * @param pageSize the number of rows displayed on each page
     */
    public void setServices(UtilizatorService userService,
                            PrietenieService friendshipService,
                            CererePrietenieService requestService,
                            ReportService reportService,
                            int pageSize) {
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.requestService = requestService;
        this.reportService = reportService;
        this.pageSize = pageSize;

        userService.addObserver(this::updateUsers);
        friendshipService.addObserver(this::updateFriendships);
        requestService.addObserver(this::updateRequests);
        loadUsers();
    }

    private void updateUsers(EntityChangeEvent<Utilizator> event) {
        loadUsers();
        loadFriends();
        loadRequests();
    }

    private void updateFriendships(EntityChangeEvent<domain.Prietenie> event) {
        loadFriends();
        loadRequests();
    }

    private void updateRequests(EntityChangeEvent<CererePrietenie> event) {
        loadRequests();
    }

    /**
     * Reloads all displayed data after a domain change notification.
     *
     * @param event the emitted entity-change event
     */
    @Override
    public void update(EntityChangeEvent<?> event) {
        loadUsers();
        loadFriends();
        loadRequests();
    }

    private void loadUsers() {
        runOperation(() -> {
            Page<Utilizator> page = userService.getUtilizatoriOnPage(
                    new Pageable(userPage, pageSize));
            int totalPages = page.getTotalNumberOfPages(pageSize);
            if (totalPages == 0) userPage = 0;
            else if (userPage >= totalPages) userPage = totalPages - 1;
            if (page.getElementsOnPage().isEmpty() && userPage > 0
                    || (userPage + 1 > totalPages && totalPages > 0)) {
                page = userService.getUtilizatoriOnPage(
                        new Pageable(userPage, pageSize));
            }
            users.setAll(page.getElementsOnPage());
            userPageLabel.setText("Page " + (totalPages == 0 ? 0 : userPage + 1)
                    + " of " + totalPages);
            prevUserButton.setDisable(userPage == 0);
            nextUserButton.setDisable(totalPages == 0 || userPage + 1 >= totalPages);
        });
    }

    private void loadFriends() {
        Utilizator selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            friends.clear();
            friendPageLabel.setText("Page 0 of 0");
            return;
        }
        runOperation(() -> {
            Page<Utilizator> page = friendshipService.getPrieteniOnPage(
                    selected.getId(), new Pageable(friendPage, pageSize));
            int totalPages = page.getTotalNumberOfPages(pageSize);
            if (totalPages == 0) friendPage = 0;
            else if (friendPage >= totalPages) friendPage = totalPages - 1;
            if (page.getElementsOnPage().isEmpty() && friendPage > 0
                    || (friendPage + 1 > totalPages && totalPages > 0)) {
                page = friendshipService.getPrieteniOnPage(
                        selected.getId(), new Pageable(friendPage, pageSize));
            }
            friends.setAll(page.getElementsOnPage());
            friendPageLabel.setText("Page " + (totalPages == 0 ? 0 : friendPage + 1)
                    + " of " + totalPages);
            prevFriendButton.setDisable(friendPage == 0);
            nextFriendButton.setDisable(totalPages == 0 || friendPage + 1 >= totalPages);
        });
    }

    @FXML
    private void onPrevFriend() {
        if (friendPage > 0) {
            friendPage--;
            loadFriends();
        }
    }

    @FXML
    private void onNextFriend() {
        friendPage++;
        loadFriends();
    }

    private void loadRequests() {
        Utilizator selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            requests.clear();
            requestPageLabel.setText("Page 0 of 0");
            prevRequestButton.setDisable(true);
            nextRequestButton.setDisable(true);
            return;
        }
        runOperation(() -> {
            Page<CererePrietenie> page = requestService.getReceivedRequestsOnPage(
                    selected.getId(), new Pageable(requestPage, pageSize));
            int totalPages = page.getTotalNumberOfPages(pageSize);
            if (totalPages == 0) requestPage = 0;
            else if (requestPage >= totalPages) requestPage = totalPages - 1;
            if (page.getElementsOnPage().isEmpty() && requestPage > 0
                    || (requestPage + 1 > totalPages && totalPages > 0)) {
                page = requestService.getReceivedRequestsOnPage(
                        selected.getId(), new Pageable(requestPage, pageSize));
            }
            requests.setAll(page.getElementsOnPage());
            requestPageLabel.setText("Page " + (totalPages == 0 ? 0 : requestPage + 1)
                    + " of " + totalPages);
            prevRequestButton.setDisable(requestPage == 0);
            nextRequestButton.setDisable(totalPages == 0 || requestPage + 1 >= totalPages);
        });
    }

    @FXML
    private void onPrevRequest() {
        if (requestPage > 0) {
            requestPage--;
            loadRequests();
        }
    }

    @FXML
    private void onNextRequest() {
        requestPage++;
        loadRequests();
    }

    @FXML private void onPrevUser() {
        if (userPage > 0) {
            userPage--;
            loadUsers();
        }
    }

    @FXML private void onNextUser() {
        userPage++;
        loadUsers();
    }

    /** Opens the reports window for the current application data. */
    @FXML
    private void onOpenReports() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/controller/reports-view.fxml"));
            Parent root = loader.load();
            root.getStyleClass().add("dark-theme");
            Stage dialog = new Stage();
            dialog.setTitle("Social Network Reports");
            dialog.initOwner((Stage) userTable.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setScene(new Scene(root));
            ReportsController controller = loader.getController();
            Utilizator currentUser =
                    userTable.getSelectionModel().getSelectedItem();
            if (currentUser == null) {
                MessageAlert.showError((Stage) userTable.getScene().getWindow(),
                        "Select the current user first.");
                return;
            }
            controller.setServices(reportService, userService, friendshipService,
                    requestService, currentUser);
            dialog.show();
        } catch (java.io.IOException e) {
            MessageAlert.showError((Stage) userTable.getScene().getWindow(),
                    "Could not open reports: " + e.getMessage());
        }
    }

    @FXML private void onAddUser() { openUserForm(null); }

    @FXML private void onEditUser() {
        openUserForm(userTable.getSelectionModel().getSelectedItem());
    }

    private void openUserForm(Utilizator user) {
        if (user == null && userTable.getSelectionModel().getSelectedItem() != null
                && editUserButton.isArmed()) {
            user = userTable.getSelectionModel().getSelectedItem();
        }
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/controller/user-form-view.fxml"));
            Stage dialog = new Stage();
            Parent form = loader.load();
            form.getStyleClass().add("dark-theme");
            dialog.setScene(new Scene(form));
            dialog.initOwner((Stage) userTable.getScene().getWindow());
            dialog.initModality(Modality.WINDOW_MODAL);
            dialog.setTitle(user == null ? "Add user" : "Edit user");
            UserFormController controller = loader.getController();
            controller.setService(userService, user);
            dialog.showAndWait();
            if (controller.isSaved()) loadUsers();
        } catch (java.io.IOException e) {
            MessageAlert.showError((Stage) userTable.getScene().getWindow(),
                    "Could not open the user form: " + e.getMessage());
        }
    }

    @FXML
    private void onDeleteUser() {
        Utilizator selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) return;
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setHeaderText("Delete " + selected.getNume() + " "
                + selected.getPrenume() + "?");
        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) return;
        runOperation(() -> userService.delUtilizator(selected.getId()));
    }

    @FXML
    private void onInvite() {
        Utilizator selected = userTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            MessageAlert.showError((Stage) userTable.getScene().getWindow(),
                    "Select the current user first.");
            return;
        }
        try {
            Long toId = Long.parseLong(inviteToField.getText().trim());
            requestService.sendRequest(selected.getId(), toId);
            inviteToField.clear();
            loadRequests();
        } catch (NumberFormatException e) {
            runError(new IllegalArgumentException("The invited user ID must be a whole number.", e));
        } catch (IllegalArgumentException | ValidationException | ServiceException
                 | RepositoryException e) {
            runError(e);
        }
    }

    @FXML
    private void onApproveRequest() {
        respond(StatusCererePrietenie.APPROVED);
    }

    @FXML
    private void onRejectRequest() {
        respond(StatusCererePrietenie.REJECTED);
    }

    private void respond(StatusCererePrietenie status) {
        Utilizator selected = userTable.getSelectionModel().getSelectedItem();
        CererePrietenie request = requestTable.getSelectionModel().getSelectedItem();
        if (selected == null || request == null) return;
        try {
            requestService.respond(request.getId(), selected.getId(), status);
            loadFriends();
            loadRequests();
        } catch (ValidationException | ServiceException | RepositoryException
                 | IllegalArgumentException e) {
            runError(e);
        }
    }

    private void runOperation(Runnable operation) {
        try {
            operation.run();
        } catch (ValidationException | RepositoryException | ServiceException e) {
            runError(e);
        } catch (IllegalArgumentException e) {
            runError(e);
        } catch (UnsupportedOperationException e) {
            runError(e);
        }
    }

    private void runError(RuntimeException e) {
        MessageAlert.showError((Stage) userTable.getScene().getWindow(),
                e.getClass().getSimpleName().replace("Exception", "") + ": " + e.getMessage());
    }
}