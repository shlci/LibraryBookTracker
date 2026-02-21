import java.io.*;
import java.time.LocalDateTime;
import java.util.*;

public class LibraryManager {
  int validRecords = 0;
    int searchResults = 0;
    int booksAdded = 0;
    int errorCount = 0;

    List<Book> books = new ArrayList<>();
    File errorFile;

    public void run(String[] args) throws BookCatalogException {
        if (args.length < 2)
            throw new InsufficientArgumentsException("Not enough arguments");
        if (!args[0].endsWith(".txt"))
            throw new InvalidFileNameException("File must end with .txt");

        File catalogFile = new File(args[0]);
        if (!catalogFile.exists()) {
            try {
                File parent = catalogFile.getParentFile();
                if (parent != null) parent.mkdirs();
                catalogFile.createNewFile();
            } catch (IOException e) {
                throw new BookCatalogException("Cannot create catalog file");  }
   }

        errorFile = new File(catalogFile.getParent() != null ? catalogFile.getParent() : ".", "errors.log");
        readFile(catalogFile);

        String operation = args[1];
        try {
            if (operation.matches("\\d{13}")) {
                searchByISBN(operation);
            } else if (operation.split(":").length == 4) {
                addBook(operation, catalogFile);
            } else {
                searchByTitle(operation);
            }
        } catch (BookCatalogException e) {
            logError(operation, e.getClass().getSimpleName() + ": " + e.getMessage());
            errorCount++;
            System.out.println(e.getMessage());
    }
}

    void readFile(File file) {
        try (Scanner sc = new Scanner(file)) {
        while (sc.hasNextLine()) {
                String line = sc.nextLine();
                if (line.isEmpty()) continue;

                try {
                    String[] parts= line.split(":");
                    if (parts.length != 4) throw new MalformedBookEntryException("Wrong number of fields");

                    String title = parts[0];
                    String author = parts[1];
                    String isbn = parts[2];
                    int copies = Integer.parseInt(parts[3]);

                    if (title.isEmpty() || author.isEmpty()) throw new MalformedBookEntryException("Empty title or author");
                    if (!isbn.matches("\\d{13}")) throw new InvalidISBNException("ISBN must be 13 digits");
                    if (copies <= 0) throw new MalformedBookEntryException("Copies must be positive");

                    books.add(new Book(title, author, isbn, copies));
                    validRecords++;
                } catch (Exception e) {
                    logError(line, e.getClass().getSimpleName() + ": " + e.getMessage());
                    errorCount++; }
          }
        } catch (FileNotFoundException ignored) {}
    }

    void searchByTitle(String keyword) {
        printHeader();
        for (Book b : books) {
            if (b.getTitle().toLowerCase().contains(keyword.toLowerCase())) {
                printBook(b);
                searchResults++;
    }
        }
}

    void searchByISBN(String isbn) throws DuplicateISBNException {
        Book found = null;
        int count = 0;
        for (Book b : books) {
        if (b.getIsbn().equals(isbn)) {
                found = b;
                count++; }
     }
        if (count > 1) throw new DuplicateISBNException("Duplicate ISBN found");
        if (found != null) {
            printHeader();
            printBook(found);
            searchResults = 1;
     }
    }

    void addBook(String record, File file) throws BookCatalogException {
        String[] parts = record.split(":");
        if (parts.length != 4) throw new MalformedBookEntryException("Invalid record format");

        String title = parts[0];
        String author = parts[1];
        String isbn = parts[2];
        int copies = Integer.parseInt(parts[3]);

        if (title.isEmpty() || author.isEmpty()) throw new MalformedBookEntryException("Empty title or author");
        if (!isbn.matches("\\d{13}")) throw new InvalidISBNException("ISBN must be 13 digits");
        if (copies <= 0) throw new MalformedBookEntryException("Copies must be positive");

        books.add(new Book(title, author, isbn, copies));
        booksAdded = 1;

        books.sort(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER));

        try (PrintWriter writer = new PrintWriter(new FileWriter(file))) {
        for (Book b : books)
                writer.println(b.getTitle() + ":" + b.getAuthor() + ":" + b.getIsbn() + ":" + b.getCopies());
        } catch (IOException e) {
         throw new BookCatalogException("Cannot write to catalog file");
        }

        printHeader();
        printBook(books.get(books.size() - 1)); }

    void printHeader() {
        System.out.printf("%-30s %-20s %-15s %5s%n", "Title", "Author", "ISBN", "Copies");
        System.out.println("-------------------------------------------------------------"); }

    void printBook(Book b) {
        System.out.printf("%-30s %-20s %-15s %5d%n", b.getTitle(), b.getAuthor(), b.getIsbn(), b.getCopies());
    }

    void logError(String text, String message) {
        try (PrintWriter out = new PrintWriter(new FileWriter(errorFile, true))) {
            out.printf("[%s] INVALID: \"%s\" - %s%n", LocalDateTime.now(), text, message);
        } catch (IOException ignored) {}
 }

    void printStatistics() {
        System.out.println("\nNumber of valid records processed from the catalog file: " + validRecords);
        System.out.println("Number of search results: " + searchResults);
        System.out.println("Number of books added: " + booksAdded);
        System.out.println("Number of errors encountered: " + errorCount);   }
}