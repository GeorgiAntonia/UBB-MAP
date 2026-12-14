module lab.socialnetwork {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens controller to javafx.fxml;
    opens domain to javafx.base;

    exports app;
    exports controller;
    exports domain;
    exports service;
    exports repository;
    exports util.paging;
    exports util.observer;
    exports exceptions;
    exports dto.report;
}
