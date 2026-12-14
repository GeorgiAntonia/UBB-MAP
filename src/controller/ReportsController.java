package controller;

import domain.CererePrietenie;
import domain.Prietenie;
import domain.Utilizator;
import dto.report.FriendSuggestion;
import dto.report.HistoryEntry;
import dto.report.UserFriendCount;
import javafx.application.Platform;
import javafx.beans.property.SimpleLongProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import javafx.util.converter.LocalDateStringConverter;
import service.CererePrietenieService;
import service.PrietenieService;
import service.ReportService;
import service.UtilizatorService;
import util.MessageAlert;
import util.observer.EntityChangeEvent;
import util.observer.Observer;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * JavaFX window displaying the four social-network reports.
 */
public class ReportsController {
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");
    private static final DateTimeFormatter PICKER_DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @FXML private Label currentUserLabel;
    @FXML private DatePicker fromPicker;
    @FXML private DatePicker toPicker;
    @FXML private TableView<HistoryEntry> historyTable;
    @FXML private TableColumn<HistoryEntry, String> historyDateColumn;
    @FXML private TableColumn<HistoryEntry, String> historyTypeColumn;
    @FXML private TableColumn<HistoryEntry, String> historyUserColumn;
    @FXML private TableColumn<HistoryEntry, String> historyStatusColumn;

    @FXML private Spinner<Integer> topSpinner;
    @FXML private TableView<UserFriendCount> topTable;
    @FXML private TableColumn<UserFriendCount, String> topUserColumn;
    @FXML private TableColumn<UserFriendCount, Number> topCountColumn;

    @FXML private TableView<FriendSuggestion> suggestionTable;
    @FXML private TableColumn<FriendSuggestion, String> suggestionUserColumn;
    @FXML private TableColumn<FriendSuggestion, Number> suggestionCountColumn;

    @FXML private PieChart requestStatusChart;
    @FXML private BarChart<String, Number> friendshipMonthChart;

    private ReportService reportService;
    private Utilizator currentUser;

    private Observer<EntityChangeEvent<Utilizator>> userObserver;
    private Observer<EntityChangeEvent<Prietenie>> friendshipObserver;
    private Observer<EntityChangeEvent<CererePrietenie>> requestObserver;
    private UtilizatorService userService;
    private PrietenieService friendshipService;
    private CererePrietenieService requestService;
    private boolean initializingReports;

    /** Initializes table columns and default report controls. */
    @FXML
    private void initialize() {
        fromPicker.setEditable(true);
        toPicker.setEditable(true);
        fromPicker.setConverter(new LocalDateStringConverter(
                PICKER_DATE_FORMAT, PICKER_DATE_FORMAT));
        toPicker.setConverter(new LocalDateStringConverter(
                PICKER_DATE_FORMAT, PICKER_DATE_FORMAT));

        historyDateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().date().format(DATE_FORMAT)));
        historyTypeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().type()));
        historyUserColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().counterpart()));
        historyStatusColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().status() == null
                        ? "" : cell.getValue().status().name()));

        topUserColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(userName(cell.getValue().user())));
        topCountColumn.setCellValueFactory(cell ->
                new SimpleLongProperty(cell.getValue().friendCount()));

        suggestionUserColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(userName(cell.getValue().user())));
        suggestionCountColumn.setCellValueFactory(cell ->
                new SimpleLongProperty(cell.getValue().commonFriendCount()));

        topSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 50, 5));
        fromPicker.valueProperty().addListener((observable, oldValue, newValue) -> loadHistory());
        toPicker.valueProperty().addListener((observable, oldValue, newValue) -> loadHistory());
        topSpinner.valueProperty().addListener((observable, oldValue, newValue) -> loadTop());
    }

    /**
     * Configures report services and the selected current user.
     *
     * @param reportService report calculations
     * @param userService user observer source
     * @param friendshipService friendship observer source
     * @param requestService request observer source
     * @param currentUser selected current user
     */
    public void setServices(ReportService reportService,
                            UtilizatorService userService,
                            PrietenieService friendshipService,
                            CererePrietenieService requestService,
                            Utilizator currentUser) {
        this.reportService = reportService;
        this.userService = userService;
        this.friendshipService = friendshipService;
        this.requestService = requestService;
        this.currentUser = currentUser;
        currentUserLabel.setText("Current user: " + userName(currentUser)
                + " (#" + currentUser.getId() + ")");

        initializingReports = true;
        java.time.LocalDate first = java.time.LocalDate.now().minusMonths(1).withDayOfMonth(1);
        fromPicker.setValue(first);
        toPicker.setValue(java.time.LocalDate.now());
        initializingReports = false;

        userObserver = event -> Platform.runLater(this::refresh);
        friendshipObserver = event -> Platform.runLater(this::refresh);
        requestObserver = event -> Platform.runLater(this::refresh);
        userService.addObserver(userObserver);
        friendshipService.addObserver(friendshipObserver);
        requestService.addObserver(requestObserver);
        refresh();
    }

    private void refresh() {
        loadHistory();
        loadTop();
        loadSuggestions();
        loadCharts();
    }

    private void loadHistory() {
        if (reportService == null || initializingReports) {
            return;
        }
        if (fromPicker.getValue() == null || toPicker.getValue() == null) {
            historyTable.setItems(FXCollections.observableArrayList());
            MessageAlert.showError(ownerStage(), "Both the start and end dates are required.");
            return;
        }
        try {
            List<HistoryEntry> entries = reportService.history(currentUser.getId(),
                    fromPicker.getValue().atStartOfDay(),
                    toPicker.getValue().atTime(23, 59, 59));
            historyTable.setItems(FXCollections.observableArrayList(entries));
            if (entries.isEmpty()) {
                MessageAlert.showMessage(ownerStage(),
                        "No report data", "No activity was found in the selected period.");
            }
        } catch (IllegalArgumentException exception) {
            historyTable.setItems(FXCollections.observableArrayList());
            MessageAlert.showError(ownerStage(),
                    exception.getMessage());
        }
    }

    private void loadTop() {
        if (reportService == null) return;
        List<UserFriendCount> entries =
                reportService.topUsers(topSpinner.getValue());
        topTable.setItems(FXCollections.observableArrayList(entries));
        if (entries.isEmpty()) {
            MessageAlert.showMessage(ownerStage(),
                    "No report data", "No users are available for the top-users report.");
        }
    }

    private void loadSuggestions() {
        if (reportService == null) return;
        List<FriendSuggestion> entries =
                reportService.suggestions(currentUser.getId());
        suggestionTable.setItems(FXCollections.observableArrayList(entries));
        if (entries.isEmpty()) {
            MessageAlert.showMessage(ownerStage(),
                    "No report data", "No friendship suggestions were found.");
        }
    }

    private void loadCharts() {
        if (reportService == null) return;
        var statusCounts = reportService.requestStatusCounts();
        requestStatusChart.getData().setAll(
                statusCounts.stream()
                        .map(status -> new PieChart.Data(
                                status.status().name() + " (" + status.count() + ")",
                                status.count()))
                        .toList());

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        var monthCounts = reportService.friendshipsPerMonth();
        monthCounts.forEach(month ->
                series.getData().add(new XYChart.Data<>(
                        month.month().toString(), month.count())));
        friendshipMonthChart.getData().setAll(List.of(series));
        if (monthCounts.isEmpty()) {
            MessageAlert.showMessage(ownerStage(),
                    "No report data", "No new friendships were found in the statistics.");
        }
    }

    private Stage ownerStage() {
        return historyTable.getScene() == null
                ? null
                : (Stage) historyTable.getScene().getWindow();
    }

    private String userName(Utilizator user) {
        return user.getNume() + " " + user.getPrenume();
    }
}
