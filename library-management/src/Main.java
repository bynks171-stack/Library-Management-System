import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Scanner;

public final class Main {
    public static void main(String[] args) {
        try {
            Path data = Path.of("data");
            var books = Repositories.books(data.resolve("books.json"));
            var members = Repositories.members(data.resolve("members.json"));
            var loans = Repositories.loans(data.resolve("loans.json"));
            var library = new LibraryService(
                books,
                members,
                loans,
                new DailyFinePolicy(25)
            );
            Scanner in = new Scanner(System.in);

            System.out.println("=== Library Management System ===");

            while (true) {
                System.out.println(
                    "\n1. Add book   2. List books   3. Search books"
                        + "   4. Register member   5. List members"
                );
                System.out.println(
                    "6. Borrow     7. Return       8. List loans"
                        + "     9. Member fines      0. Exit"
                );

                String option = ask(in, "Choose: ");

                if (option.equals("0")) {
                    break;
                }

                try {
                    switch (option) {
                        case "1" -> {
                            library.addBook(
                                new Book(
                                    ask(in, "Book ID: "),
                                    ask(in, "Title: "),
                                    ask(in, "Author: "),
                                    Integer.parseInt(
                                        ask(in, "Number of copies: ")
                                    )
                                )
                            );
                            books.flush();
                            System.out.println("Book saved.");
                        }
                        case "2" -> library.books().forEach(
                            b -> System.out.println(
                                b + " | available: " + library.available(b.getId())
                            )
                        );
                        case "3" -> library.search(
                            ask(in, "Title or author: ")
                        ).forEach(System.out::println);
                        case "4" -> {
                            Member m = library.register(
                                ask(in, "Name: "),
                                ask(in, "Email: ")
                            );
                            members.flush();
                            System.out.println("Registered: " + m);
                        }
                        case "5" -> library.members().forEach(
                            System.out::println
                        );
                        case "6" -> {
                            Loan l = library.borrow(
                                ask(in, "Book ID: "),
                                ask(in, "Member ID: "),
                                LocalDate.now()
                            );
                            loans.flush();
                            System.out.println(
                                "Loan ID: " + l.getId()
                                    + " | due: " + l.getDueOn()
                            );
                        }
                        case "7" -> {
                            long fine = library.returnBook(
                                ask(in, "Loan ID: "),
                                LocalDate.now()
                            );
                            loans.flush();
                            System.out.printf(
                                "Returned. Fine: GBP %.2f%n",
                                fine / 100.0
                            );
                        }
                        case "8" -> library.loans().forEach(
                            l -> System.out.println(
                                l.getId()
                                    + " | book " + l.getBookId()
                                    + " | member " + l.getMemberId()
                                    + " | due " + l.getDueOn()
                                    + " | "
                                    + (l.isActive() ? "ACTIVE" : "RETURNED")
                            )
                        );
                        case "9" -> System.out.printf(
                            "Accrued fines: GBP %.2f%n",
                            library.accruedFines(
                                ask(in, "Member ID: "),
                                LocalDate.now()
                            ) / 100.0
                        );
                        default -> System.out.println(
                            "Please choose 0 to 9."
                        );
                    }
                } catch (IllegalArgumentException e) {
                    System.out.println(
                        "Invalid input: " + e.getMessage()
                    );
                }
            }

            System.out.println("Goodbye!");
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    private static String ask(Scanner in, String prompt) {
        System.out.print(prompt);

        if (!in.hasNextLine()) {
            throw new IllegalArgumentException("Input ended");
        }

        return in.nextLine().trim();
    }
}
