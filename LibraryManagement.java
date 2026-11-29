
import java.sql.*;
import java.util.*;

class Book {
    int bookId;
    String bookName;
    String author;
    String category;
    int availableCopies;

    Book(int bookId, String bookName, String author, String category, int availableCopies) {
        this.bookId = bookId;
        this.bookName = bookName;
        this.author = author;
        this.category = category;
        this.availableCopies = availableCopies;
    }

    public String toString() {
        return bookId + " " + bookName + " " + author + " " + category + " " + availableCopies;
    }
}

public class LibraryManagement {

    public static void main(String[] args) {

        String url = "jdbc:mysql://localhost:3306/LibraryDB2";
        String username = "root";
        String password = "keerthu@8889";

        ArrayList<Book> books = new ArrayList<>();
        HashSet<String> authors = new HashSet<>();

        Scanner sc = new Scanner(System.in);

        try {
            Connection con = DriverManager.getConnection(url, username, password);

            System.out.println("Database Connected Successfully!");

            String query = "SELECT * FROM book_records";
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery(query);

            while (rs.next()) {
                Book b = new Book(
                    rs.getInt("book_id"),
                    rs.getString("book_name"),
                    rs.getString("author"),
                    rs.getString("category"),
                    rs.getInt("available_copies")
                );

                books.add(b);
                authors.add(b.author);
            }

            int choice;

            do {
                System.out.println("\n----- LIBRARY MENU -----");
                System.out.println("1. Display All Books");
                System.out.println("2. Display Unique Authors");
                System.out.println("3. Search Book By ID");
                System.out.println("4. Display Books By Category");
                System.out.println("5. Update Available Copies");
                System.out.println("6. Delete Book");
                System.out.println("7. Exit");

                System.out.print("Enter your choice: ");
                choice = sc.nextInt();
                sc.nextLine();

                switch (choice) {

                    case 1:
                        System.out.println("\nAll Books:");

                        for (Book b : books) {
                            System.out.println(b);
                        }
                        break;

                    case 2:
                        System.out.println("\nUnique Authors:");

                        for (String author : authors) {
                            System.out.println(author);
                        }
                        break;

                    case 3:
                        System.out.print("Enter Book ID: ");
                        int searchId = sc.nextInt();

                        boolean found = false;

                        for (Book b : books) {
                            if (b.bookId == searchId) {
                                System.out.println("Book Found: " + b);
                                found = true;
                                break;
                            }
                        }

                        if (!found) {
                            System.out.println("Book Not Found!");
                        }
                        break;

                    case 4:
                        System.out.print("Enter Category: ");
                        String category = sc.nextLine();

                        boolean categoryFound = false;

                        for (Book b : books) {
                            if (b.category.equalsIgnoreCase(category)) {
                                System.out.println(b);
                                categoryFound = true;
                            }
                        }

                        if (!categoryFound) {
                            System.out.println("No Books Found!");
                        }
                        break;

                    case 5:
                        System.out.print("Enter Book ID: ");
                        int updateId = sc.nextInt();

                        Book updateBook = null;

                        for (Book b : books) {
                            if (b.bookId == updateId) {
                                updateBook = b;
                                break;
                            }
                        }

                        if (updateBook != null) {

                            System.out.print("Enter New Available Copies: ");
                            int copies = sc.nextInt();

                            String update = "UPDATE book_records SET available_copies = ? WHERE book_id = ?";

                            PreparedStatement ps = con.prepareStatement(update);
                            ps.setInt(1, copies);
                            ps.setInt(2, updateId);

                            ps.executeUpdate();

                            updateBook.availableCopies = copies;

                            System.out.println("Copies Updated Successfully!");

                            ps.close();

                        } else {
                            System.out.println("Book Not Found!");
                        }
                        break;

                    case 6:
                        System.out.print("Enter Book ID to Delete: ");
                        int deleteId = sc.nextInt();

                        String delete = "DELETE FROM book_records WHERE book_id = ?";

                        PreparedStatement ps = con.prepareStatement(delete);
                        ps.setInt(1, deleteId);

                        int result = ps.executeUpdate();

                        if (result > 0) {

                            books.removeIf(b -> b.bookId == deleteId);

                            authors.clear();

                            for (Book b : books) {
                                authors.add(b.author);
                            }

                            System.out.println("Book Deleted Successfully!");

                        } else {
                            System.out.println("Book Not Found!");
                        }

                        ps.close();
                        break;

                    case 7:
                        System.out.println("Program Exited!");
                        break;

                    default:
                        System.out.println("Invalid Choice!");
                }

            } while (choice != 7);

            System.out.println("\nFinal Book List:");

            for (Book b : books) {
                System.out.println(b);
            }

            System.out.println("\nUnique Authors:");

            for (String author : authors) {
                System.out.println(author);
            }

            System.out.println("\nTotal Books: " + books.size());

            rs.close();
            st.close();
            con.close();
            sc.close();

        } catch (Exception e) {
            System.out.println(e);
        }
    }
}
