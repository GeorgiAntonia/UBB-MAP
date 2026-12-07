package ui;

import domain.Utilizator;
import domain.Prietenie;
import domain.Tuple;
import exceptions.*;
import service.PrietenieService;
import service.UtilizatorService;

import java.util.Scanner;
import util.paging.Page;
import util.paging.Pageable;

/** Provides the interactive console interface for social-network operations. */
public class UI {
    private final UtilizatorService utilizatorService;
    private final PrietenieService prietenieService;
    private final Scanner scanner;
    private final int pageSize;

    /**
     * Creates a console UI for the service.
     *
     * @param utilizatorService the service used to perform user operations
     * @param prietenieService the service used to perform friendship operations
     * @throws IllegalArgumentException if either service is {@code null}
     */
    public UI(UtilizatorService utilizatorService, PrietenieService prietenieService) {
        this(utilizatorService, prietenieService, 5);
    }

    /**
     * Creates a console UI with a configured page size.
     *
     * @param utilizatorService the service used to perform user operations
     * @param prietenieService the service used to perform friendship operations
     * @param pageSize the number of elements displayed per page
     * @throws IllegalArgumentException if a service is {@code null} or the page size is not positive
     */
    public UI(UtilizatorService utilizatorService, PrietenieService prietenieService, int pageSize) {
        if (utilizatorService == null || prietenieService == null) {
            throw new IllegalArgumentException("The services cannot be null!");
        }
        if (pageSize <= 0) throw new IllegalArgumentException("The page size must be positive!");
        this.utilizatorService = utilizatorService;
        this.prietenieService = prietenieService;
        this.pageSize = pageSize;
        this.scanner = new Scanner(System.in);
    }

    /**
     * Displays the command menu and handles commands until the user exits.
     * Operation errors are printed to the console and the menu continues.
     *
     * @throws java.util.NoSuchElementException if console input ends before the user exits
     */
    public void start() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- Social Network ---");
            System.out.println("1. Add user");
            System.out.println("2. Delete user");
            System.out.println("3. Add friendship");
            System.out.println("4. Delete friendship");
            System.out.println("5. Show number of communities");
            System.out.println("6. Show the most sociable community");
            System.out.println("7. Show all users");
            System.out.println("8. Show all friendships");
            System.out.println("9. Show friends of a user (paged)");
            System.out.println("0. Exit");
            System.out.print("Choose an option: ");

            String optiune = scanner.nextLine();

            try {
                switch (optiune) {
                    case "1":
                        addUtilizator();
                        break;
                    case "2":
                        delUtilizator();
                        break;
                    case "3":
                        addPrietenie();
                        break;
                    case "4":
                        delPrietenie();
                        break;
                    case "5":
                        showNrComunitati();
                        break;
                    case "6":
                        showMostSociabilaComunitate();
                        break;
                    case "7":
                        showUtilizatori();
                        break;
                    case "8":
                        showPrietenii();
                        break;
                    case "9":
                        showPrieteniPaged();
                        break;
                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid option!");
                }
            } catch (ValidationException | RepositoryException | ServiceException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IllegalArgumentException e) {
                System.out.println("Invalid input: " + e.getMessage());
            } catch (UnsupportedOperationException e) {
                System.out.println("The operation is not implemented for the configured repository: " + e.getMessage());
            }
        }
    }

    /**
     * Reads and adds a user using values entered in the console.
     *
     * @throws ServiceException if a user with that name and surname already exists
     * @throws ValidationException if the user fields fail validation
     * @throws RepositoryException if persistence fails
     */
    private void addUtilizator() {
        System.out.print("Last name: ");
        String nume = scanner.nextLine();

        System.out.print("First name: ");
        String prenume = scanner.nextLine();
        Utilizator u = new Utilizator(nume, prenume);
        utilizatorService.addUtilizator(u);
        System.out.println("User added successfully! ID: " + u.getId());
    }

    /**
     * Reads a user's ID and removes that user from the network.
     *
     * @throws IllegalArgumentException if the ID is invalid
     * @throws RepositoryException if persistence fails
     */
    private void delUtilizator() {
        long id = readId("user to delete");
        Utilizator sters = utilizatorService.delUtilizator(id);
        if (sters != null) {
            System.out.println("The user was deleted.");
        } else {
            System.out.println("The user was not found.");
        }
    }

    /**
     * Reads two user IDs and creates a friendship between them.
     *
     * @throws ValidationException if the friendship cannot be created
     * @throws ServiceException if either user is missing
     * @throws RepositoryException if persistence fails
     */
    private void addPrietenie() {
        long id1 = readId("first user");
        long id2 = readId("second user");

        prietenieService.addPrietenie(id1, id2);
        System.out.println("Friendship added successfully!");
    }

    /**
     * Reads two user IDs and removes the friendship between them, if present.
     */
    private void delPrietenie() {
        long id1 = readId("first user");
        long id2 = readId("second user");

        if (prietenieService.delPrietenie(id1, id2) == null) {
            System.out.println("The friendship was not found.");
        } else {
            System.out.println("Friendship removed.");
        }
    }

    /** Prints the number of connected communities. */
    private void showNrComunitati() {
        int nr = prietenieService.getNrComunitati();
        System.out.println("Number of communities (connected components): " + nr);
    }

    /** Prints the users in the most sociable community. */
    private void showMostSociabilaComunitate() {
        System.out.println("The most sociable community consists of users:");
        prietenieService.getMostSociabilaComunitate().stream()
                .map(user -> user.getFirst() + " " + user.getSecond())
                .forEach(System.out::println);
    }

    /** Prints users one page at a time. */
    private void showUtilizatori() {
        int pageNumber = 0;
        while (true) {
            Page<Utilizator> page = utilizatorService.getUtilizatoriOnPage(new Pageable(pageNumber, pageSize));
            int totalPages = page.getTotalNumberOfPages(pageSize);
            printPage("Users", page.getElementsOnPage(), pageNumber, totalPages);
            String command = navigationCommand(pageNumber, totalPages);
            if (command.equals("Q")) return;
            if (command.equals("N") && (pageNumber + 1) * pageSize < page.getTotalNumberOfElements()) pageNumber++;
            if (command.equals("P") && pageNumber > 0) pageNumber--;
        }
    }

    /** Prints one user's friends one page at a time. */
    private void showPrieteniPaged() {
        long userId = readId("user whose friends to show");
        if (utilizatorService.findUtilizatorById(userId).isEmpty()) {
            System.out.println("The user was not found.");
            return;
        }
        int pageNumber = 0;
        while (true) {
            Page<Utilizator> page = prietenieService.getPrieteniOnPage(userId, new Pageable(pageNumber, pageSize));
            int totalPages = page.getTotalNumberOfPages(pageSize);
            printPage("Friends", page.getElementsOnPage(), pageNumber, totalPages);
            String command = navigationCommand(pageNumber, totalPages);
            if (command.equals("Q")) return;
            if (command.equals("N") && (pageNumber + 1) * pageSize < page.getTotalNumberOfElements()) pageNumber++;
            if (command.equals("P") && pageNumber > 0) pageNumber--;
        }
    }

    private <E> void printPage(String title, Iterable<E> elements, int pageNumber, int totalPages) {
        System.out.println(title + " - Page " + (pageNumber + 1) + " of " + totalPages);
        boolean hasElements = false;
        for (E element : elements) {
            hasElements = true;
            System.out.println(element);
        }
        if (!hasElements) System.out.println("There are no entries on this page.");
    }

    private String navigationCommand(int pageNumber, int totalPages) {
        System.out.print("Navigation (N=next, P=previous, Q=quit): ");
        String command = scanner.nextLine().trim().toUpperCase();
        if (!command.equals("N") && !command.equals("P") && !command.equals("Q")) {
            System.out.println("Invalid navigation command!");
            return "";
        }
        if (command.equals("N") && (totalPages == 0 || pageNumber + 1 >= totalPages)) {
            System.out.println("This is the last page.");
            return "";
        }
        if (command.equals("P") && pageNumber == 0) {
            System.out.println("This is the first page.");
            return "";
        }
        return command;
    }

    /** Prints every friendship in the network. */
    private void showPrietenii() {
        final boolean[] existaPrietenii = {false};
        System.out.println("Friendships in the network:");
        prietenieService.getAllPrietenie().forEach(prietenie -> {
            Tuple<Long, Long> id = prietenie.getId();
            Utilizator first = utilizatorService.findUtilizatorById(id.getFirst())
                    .orElseThrow(() -> new ServiceException("A friendship refers to a missing user."));
            Utilizator second = utilizatorService.findUtilizatorById(id.getSecond())
                    .orElseThrow(() -> new ServiceException("A friendship refers to a missing user."));
            System.out.println(id.getFirst() + " (" + first.getNume() + " " + first.getPrenume() + ") - " +
                    id.getSecond() + " (" + second.getNume() + " " + second.getPrenume() + ");" + prietenie.getData());
            existaPrietenii[0] = true;
        });
        if (!existaPrietenii[0]) {
            System.out.println("There are no friendships.");
        }
    }

    private Tuple<String, String> readUserKey(String label) {
        System.out.println("Enter the data for " + label + ":");
        System.out.print("Last name: ");
        String nume = scanner.nextLine();
        System.out.print("First name: ");
        String prenume = scanner.nextLine();
        return new Tuple<>(nume, prenume);
    }

    private long readId(String label) {
        System.out.print("Enter ID for " + label + ": ");
        try {
            return Long.parseLong(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID must be a whole number.", e);
        }
    }
}