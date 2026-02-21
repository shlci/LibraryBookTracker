public class Main {
    public static void main(String[] args) {

        LibraryManager manager = new LibraryManager();

        try {
            manager.run(args);
        } catch (Exception e) {
            System.out.println(e.getMessage());

        } finally {
            manager.printStatistics();
            System.out.println("Thank you for using the Library Book Tracker !"); }
    }
}