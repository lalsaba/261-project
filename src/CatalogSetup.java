import java.io.FileNotFoundException;
import java.time.LocalDateTime;
import java.util.ArrayList;

public class CatalogSetup {
    public static void main(String[] args) throws FileNotFoundException {
        ArrayList<Course> catalog = new ArrayList<>();

        catalog.add(new Course("Algorithms", "ICS202", "Rania",
                LocalDateTime.of(2026, 12, 1, 8, 0),
                LocalDateTime.of(2026, 12, 1, 9, 0), "mw", "22-311"));

        catalog.add(new Course("Calc2", "MATH102", "Munira",
                LocalDateTime.of(2026, 12, 1, 9, 0),
                LocalDateTime.of(2026, 12, 1, 10, 0), "utr", "7-120"));

        catalog.add(new Course("Physics", "PHYS102", "Ahmed",
                LocalDateTime.of(2026, 12, 1, 10, 0),
                LocalDateTime.of(2026, 12, 1, 11, 0), "utr", "6-125"));

        catalog.add(new Course("English", "ENGL214", "Dawn",
                LocalDateTime.of(2026, 12, 1, 11, 0),
                LocalDateTime.of(2026, 12, 1, 12, 0), "utr", "7-122"));

        catalog.add(new Course("Linear Algebra", "MATH208", "Fahad",
                LocalDateTime.of(2026, 12, 1, 12, 0),
                LocalDateTime.of(2026, 12, 1, 13, 0), "mw", "5-112"));

        catalog.add(new Course("Java", "ICS108", "Eman",
                LocalDateTime.of(2026, 12, 1, 13, 0),
                LocalDateTime.of(2026, 12, 1, 14, 0), "mw", "22-339"));

        catalog.add(new Course("Statistics", "STAT201", "Layla",
                LocalDateTime.of(2026, 12, 1, 14, 0),
                LocalDateTime.of(2026, 12, 1, 15, 0), "ut", "8-210"));

        catalog.add(new Course("Business", "BUS200", "Khalid",
                LocalDateTime.of(2026, 12, 1, 15, 0),
                LocalDateTime.of(2026, 12, 1, 16, 0), "mw", "24-1001"));


        catalog.add(new Course("Arabic", "IAS121", "Huda",
                LocalDateTime.of(2026, 12, 1, 17, 0),
                LocalDateTime.of(2026, 12, 1, 18, 0), "utr", "7-301"));

        FileManager.saveCatalog(catalog);
        System.out.println("catalog.txt written with " + catalog.size() + " courses.");
    }
}