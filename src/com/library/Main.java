package com.library;

import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console entry point for the Library Management System. */
public class Main {

    private static final Scanner   sc        = new Scanner(System.in);
    private static final BookDAO   bookDAO   = new BookDAO();
    private static final MemberDAO memberDAO = new MemberDAO();
    private static final IssueDAO  issueDAO  = new IssueDAO();

    // =========================================================================
    // Entry point
    // =========================================================================

    public static void main(String[] args) {
        printBanner();
        while (true) {
            printMenu();
            int choice = readInt("Enter choice: ");
            try {
                switch (choice) {
                    // ----- Books -----
                    case 1:  addBook();           break;
                    case 2:  viewBooks();         break;
                    case 3:  searchBooks();       break;
                    case 4:  updateBook();        break;
                    case 5:  deleteBook();        break;
                    // ----- Members -----
                    case 6:  addMember();         break;
                    case 7:  viewMembers();       break;
                    case 8:  searchMembers();     break;
                    case 9:  deleteMember();      break;
                    // ----- Issues -----
                    case 10: issueBook();         break;
                    case 11: returnBook();        break;
                    case 12: viewActiveIssues();  break;
                    case 13: viewMemberHistory(); break;
                    case 14: viewOverdueReport(); break;
                    // ----- Exit -----
                    case 0:
                        System.out.println("\nGoodbye! Happy reading.");
                        sc.close();
                        return;
                    default:
                        System.out.println("Invalid choice. Please try again.");
                }
            } catch (LibraryException e) {
                System.out.println("[Error] " + e.getMessage());
            } catch (SQLException e) {
                System.out.println("[Database Error] " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // Menu & banner
    // =========================================================================

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║      LIBRARY MANAGEMENT SYSTEM           ║");
        System.out.println("╚══════════════════════════════════════════╝");
    }

    private static void printMenu() {
        System.out.println("\n┌─── BOOKS ──────────────────────────────────┐");
        System.out.println("│  1. Add Book        2. View All Books       │");
        System.out.println("│  3. Search Books    4. Update Book          │");
        System.out.println("│  5. Delete Book                             │");
        System.out.println("├─── MEMBERS ────────────────────────────────┤");
        System.out.println("│  6. Add Member      7. View All Members     │");
        System.out.println("│  8. Search Members  9. Delete Member        │");
        System.out.println("├─── ISSUES ─────────────────────────────────┤");
        System.out.println("│ 10. Issue Book     11. Return Book          │");
        System.out.println("│ 12. Active Issues  13. Member History       │");
        System.out.println("│ 14. Overdue Report                          │");
        System.out.println("├────────────────────────────────────────────┤");
        System.out.println("│  0. Exit                                    │");
        System.out.println("└────────────────────────────────────────────┘");
    }

    // =========================================================================
    // Book operations
    // =========================================================================

    private static void addBook() throws SQLException, LibraryException {
        System.out.println("\n--- Add Book ---");
        String title  = readLine("Title  : ");
        String author = readLine("Author : ");
        int    qty    = readPositiveInt("Quantity: ");
        bookDAO.addBook(new Book(title, author, qty));
        System.out.println("Book added successfully.");
    }

    private static void viewBooks() throws SQLException {
        System.out.println("\n--- All Books ---");
        printBookHeader();
        List<Book> books = bookDAO.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("  No books found.");
        } else {
            books.forEach(System.out::println);
        }
        System.out.printf("  Total: %d book(s)%n", books.size());
    }

    private static void searchBooks() throws SQLException {
        System.out.println("\n--- Search Books ---");
        String keyword = readLine("Search by title / author: ");
        List<Book> books = bookDAO.searchBooks(keyword);
        if (books.isEmpty()) {
            System.out.println("  No matching books found.");
        } else {
            printBookHeader();
            books.forEach(System.out::println);
            System.out.printf("  Found: %d book(s)%n", books.size());
        }
    }

    private static void updateBook() throws SQLException, LibraryException {
        System.out.println("\n--- Update Book ---");
        int id = readPositiveInt("Book ID to update: ");
        Book existing = bookDAO.getById(id);
        if (existing == null) throw new LibraryException("Book not found (ID=" + id + ").");
        System.out.println("  Current: " + existing);
        String title  = readLine("New title  [" + existing.getTitle()  + "]: ");
        String author = readLine("New author [" + existing.getAuthor() + "]: ");
        int    qty    = readPositiveInt("New total quantity [" + existing.getQuantity() + "]: ");
        // Accept blank = keep existing value
        if (title.isEmpty())  title  = existing.getTitle();
        if (author.isEmpty()) author = existing.getAuthor();
        bookDAO.updateBook(id, title, author, qty);
        System.out.println("Book updated successfully.");
    }

    private static void deleteBook() throws SQLException, LibraryException {
        System.out.println("\n--- Delete Book ---");
        int id = readPositiveInt("Book ID to delete: ");
        if (!bookDAO.deleteBook(id)) throw new LibraryException("Book not found (ID=" + id + ").");
        System.out.println("Book deleted successfully.");
    }

    // =========================================================================
    // Member operations
    // =========================================================================

    private static void addMember() throws SQLException, LibraryException {
        System.out.println("\n--- Add Member ---");
        String name  = readLine("Name  : ");
        String email = readLine("Email : ");
        String phone = readLine("Phone : ");
        memberDAO.addMember(new Member(name, email, phone));
        System.out.println("Member added successfully.");
    }

    private static void viewMembers() throws SQLException {
        System.out.println("\n--- All Members ---");
        printMemberHeader();
        List<Member> members = memberDAO.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("  No members found.");
        } else {
            members.forEach(System.out::println);
        }
        System.out.printf("  Total: %d member(s)%n", members.size());
    }

    private static void searchMembers() throws SQLException {
        System.out.println("\n--- Search Members ---");
        String keyword = readLine("Search by name / email / phone: ");
        List<Member> members = memberDAO.searchMembers(keyword);
        if (members.isEmpty()) {
            System.out.println("  No matching members found.");
        } else {
            printMemberHeader();
            members.forEach(System.out::println);
            System.out.printf("  Found: %d member(s)%n", members.size());
        }
    }

    private static void deleteMember() throws SQLException, LibraryException {
        System.out.println("\n--- Delete Member ---");
        int id = readPositiveInt("Member ID to delete: ");
        Member m = memberDAO.getById(id);
        if (m == null) throw new LibraryException("Member not found (ID=" + id + ").");
        System.out.println("  Member: " + m);
        String confirm = readLine("Confirm delete? (yes/no): ");
        if (!confirm.equalsIgnoreCase("yes")) {
            System.out.println("Delete cancelled.");
            return;
        }
        memberDAO.deleteMember(id);
        System.out.println("Member deleted successfully.");
    }

    // =========================================================================
    // Issue / Return operations
    // =========================================================================

    private static void issueBook() throws SQLException, LibraryException {
        System.out.println("\n--- Issue Book ---");
        int bookId   = readPositiveInt("Book ID  : ");
        int memberId = readPositiveInt("Member ID: ");
        if (!memberDAO.exists(memberId))
            throw new LibraryException("Member not found (ID=" + memberId + ").");
        issueDAO.issueBook(bookId, memberId);
        System.out.printf("Book issued successfully. Due in %d days.%n", IssueDAO.LOAN_DAYS);
    }

    private static void returnBook() throws SQLException, LibraryException {
        System.out.println("\n--- Return Book ---");
        int issueId = readPositiveInt("Issue ID: ");
        double fine = issueDAO.returnBook(issueId);
        if (fine > 0)
            System.out.printf("Book returned late. Fine charged: Rs. %.2f%n", fine);
        else
            System.out.println("Book returned on time. No fine charged.");
    }

    private static void viewActiveIssues() throws SQLException {
        System.out.println("\n--- Active Issues (Unreturned Books) ---");
        List<String> rows = issueDAO.getActiveIssues();
        if (rows.isEmpty()) {
            System.out.println("  No active issues.");
        } else {
            rows.forEach(System.out::println);
            System.out.printf("  Total active: %d%n", rows.size());
        }
    }

    private static void viewMemberHistory() throws SQLException, LibraryException {
        System.out.println("\n--- Member Issue History ---");
        int memberId = readPositiveInt("Member ID: ");
        Member m = memberDAO.getById(memberId);
        if (m == null) throw new LibraryException("Member not found (ID=" + memberId + ").");
        System.out.println("  Member: " + m);
        System.out.println();
        List<String> rows = issueDAO.getIssuesByMember(memberId);
        if (rows.isEmpty()) {
            System.out.println("  No issue history for this member.");
        } else {
            rows.forEach(System.out::println);
            System.out.printf("  Total records: %d%n", rows.size());
        }
    }

    private static void viewOverdueReport() throws SQLException {
        System.out.println("\n--- Overdue Books Report ---");
        List<String> rows = issueDAO.getOverdueIssues();
        if (rows.isEmpty()) {
            System.out.println("  No overdue books. All clear!");
        } else {
            System.out.printf("  *** %d overdue issue(s) ***%n%n", rows.size());
            rows.forEach(System.out::println);
        }
    }

    // =========================================================================
    // Column headers
    // =========================================================================

    private static void printBookHeader() {
        System.out.printf("%-4s %-35s %-25s %-8s %-9s%n",
                "ID", "Title", "Author", "Total", "Available");
        System.out.println("-".repeat(85));
    }

    private static void printMemberHeader() {
        System.out.printf("%-4s %-25s %-30s %-15s%n",
                "ID", "Name", "Email", "Phone");
        System.out.println("-".repeat(78));
    }

    // =========================================================================
    // Input helpers
    // =========================================================================

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return sc.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readLine(prompt));
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    /** Reads an integer that must be > 0. */
    private static int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) return value;
            System.out.println("  Value must be greater than 0.");
        }
    }
}
