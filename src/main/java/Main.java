import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Scanner;

class InvalidDataException extends Exception {
  public InvalidDataException(String message) {
    super(message);
  }
}

class InvalidAgeException extends Exception {
  public InvalidAgeException(String message) {
    super(message);
  }
}

class DuplicateAlbumNumberException extends Exception {
  public DuplicateAlbumNumberException(String message) {
    super(message);
  }
}

class Main {
  private static final DateTimeFormatter DATE_FORMATTER =
      DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

  public static void main(String[] args) {
    Service s = new Service();
    Scanner scanner = new Scanner(System.in);
    boolean running = true;

    while (running) {
      System.out.println("\n--- MENU ---");
      System.out.println("1. Dodaj nowego studenta");
      System.out.println("2. Wypisz wszystkich studentów");
      System.out.println("3. Wyszukaj studenta po numerze albumu");
      System.out.println("4. Usuń studenta");
      System.out.println("5. Zaktualizuj dane studenta (zmiana wieku)");
      System.out.println("6. Wyświetl posortowaną listę studentów");
      System.out.println("7. Filtruj studentów");
      System.out.println("0. Wyjście");
      System.out.print("Wybierz opcję: ");

      String choice = scanner.nextLine().trim();

      try {
        switch (choice) {
          case "1":
            String albumNumber = readUniqueAlbumNumber(scanner, s);
            String name = readNonEmptyText(scanner, "Podaj imię studenta: ", "Imię nie może być puste.");
            String surname = readNonEmptyText(scanner, "Podaj nazwisko studenta: ", "Nazwisko nie może być puste.");
            int age = readValidAge(scanner, "Podaj wiek studenta (16-100): ");
            String birthDate = readValidBirthDate(scanner);

            s.addStudent(new Student(albumNumber, name, surname, age, birthDate));
            System.out.println("Dodano studenta do bazy.");
            break;

          case "2":
            Collection<Student> students = s.getStudents();
            if (students.isEmpty()) {
              System.out.println("Baza studentów jest pusta.");
            } else {
              for (Student current : students) {
                System.out.println(current.ToString());
              }
            }
            break;

          case "3":
            System.out.print("Podaj numer albumu do wyszukania: ");
            String searchAlbum = scanner.nextLine().trim();
            Student found = s.findStudentByAlbumNumber(searchAlbum);
            if (found != null) {
              System.out.println("Znaleziono: " + found.ToString());
            } else {
              System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            }
            break;

          case "4":
            System.out.print("Podaj numer albumu studenta do usunięcia: ");
            String delAlbum = scanner.nextLine().trim();
            if (s.removeStudentByAlbumNumber(delAlbum)) {
              System.out.println("Usunięto studenta z bazy.");
            } else {
              System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            }
            break;

          case "5":
            System.out.print("Podaj numer albumu studenta: ");
            String updAlbum = scanner.nextLine().trim();
            if (s.findStudentByAlbumNumber(updAlbum) == null) {
              System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
              break;
            }
            int newAge = readValidAge(scanner, "Podaj nowy wiek (16-100): ");
            s.updateStudentAgeByAlbumNumber(updAlbum, newAge);
            System.out.println("Zaktualizowano wiek studenta.");
            break;

          case "6":
            displaySortedStudents(scanner, s);
            break;

          case "7":
            filterStudentsByAge(scanner, s);
            break;

          case "0":
            running = false;
            System.out.println("Zamykanie programu...");
            break;

          default:
            System.out.println("Nieprawidłowa opcja. Wybierz 1, 2, 3, 4, 5, 6, 7 lub 0.");
        }
      } catch (IOException e) {
        System.out.println("Błąd operacji na pliku: " + e.getMessage());
      }
    }

    scanner.close();
  }

  private static void displaySortedStudents(Scanner scanner, Service s) throws IOException {
    ArrayList<Student> students = new ArrayList<Student>(s.getStudents());
    if (students.isEmpty()) {
      System.out.println("Baza studentów jest pusta.");
      return;
    }

    System.out.println("\nWybierz kryterium sortowania:");
    System.out.println("1. Alfabetycznie według imienia i nazwiska");
    System.out.println("2. Według wieku - rosnąco");
    System.out.println("3. Według wieku - malejąco");
    System.out.println("4. Według numeru albumu");
    System.out.print("Wybierz opcję: ");

    String sortChoice = scanner.nextLine().trim();
    Comparator<Student> comparator = null;

    switch (sortChoice) {
      case "1":
        comparator = Comparator
            .comparing(Student::GetName, String.CASE_INSENSITIVE_ORDER)
            .thenComparing(Student::GetSurname, String.CASE_INSENSITIVE_ORDER);
        break;
      case "2":
        comparator = Comparator.comparingInt(Student::GetAge);
        break;
      case "3":
        comparator = Comparator.comparingInt(Student::GetAge).reversed();
        break;
      case "4":
        comparator = Comparator.comparing(Student::GetAlbumNumber, String.CASE_INSENSITIVE_ORDER);
        break;
      default:
        System.out.println("Nieprawidłowe kryterium sortowania.");
        return;
    }

    students.sort(comparator);

    System.out.println("\n--- Posortowana lista studentów ---");
    for (Student current : students) {
      System.out.println(current.ToString());
    }
  }

  private static void filterStudentsByAge(Scanner scanner, Service s) throws IOException {
    int minAge;
    int maxAge;

    while (true) {
      minAge = readInt(scanner, "Podaj minimalny wiek: ");
      maxAge = readInt(scanner, "Podaj maksymalny wiek: ");
      if (minAge > maxAge) {
        System.out.println("Błąd: minimalny wiek nie może być większy niż maksymalny. Spróbuj ponownie.");
      } else {
        break;
      }
    }

    Collection<Student> filtered = s.filterStudentsByAgeRange(minAge, maxAge);
    if (filtered.isEmpty()) {
      System.out.println("Nie znaleziono studentów w przedziale wiekowym od " + minAge + " do " + maxAge + " lat.");
    } else {
      System.out.println("\n--- Studenci w wieku od " + minAge + " do " + maxAge + " lat ---");
      for (Student current : filtered) {
        System.out.println(current.ToString());
      }
    }
  }

  private static int readInt(Scanner scanner, String prompt) {
    while (true) {
      try {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
      } catch (NumberFormatException e) {
        System.out.println("Błąd: podana wartość musi być liczbą całkowitą. Spróbuj ponownie.");
      }
    }
  }

  private static String readUniqueAlbumNumber(Scanner scanner, Service s) throws IOException {
    while (true) {
      try {
        System.out.print("Podaj numer albumu: ");
        String albumNumber = scanner.nextLine().trim().replace(" ", "-");
        if (albumNumber.isEmpty()) {
          throw new InvalidDataException("Numer albumu nie może być pusty.");
        }
        if (s.findStudentByAlbumNumber(albumNumber) != null) {
          throw new DuplicateAlbumNumberException("Student o podanym numerze albumu już istnieje.");
        }
        return albumNumber;
      } catch (InvalidDataException | DuplicateAlbumNumberException e) {
        System.out.println("Błąd: " + e.getMessage() + " Spróbuj ponownie.");
      }
    }
  }

  private static String readNonEmptyText(Scanner scanner, String prompt, String errorMessage) {
    while (true) {
      try {
        System.out.print(prompt);
        String text = scanner.nextLine().trim();
        if (text.isEmpty()) {
          throw new InvalidDataException(errorMessage);
        }
        return text.replace(" ", "-");
      } catch (InvalidDataException e) {
        System.out.println("Błąd: " + e.getMessage() + " Spróbuj ponownie.");
      }
    }
  }

  private static int readValidAge(Scanner scanner, String prompt) {
    while (true) {
      try {
        System.out.print(prompt);
        int age = Integer.parseInt(scanner.nextLine().trim());
        if (age < 16 || age > 100) {
          throw new InvalidAgeException("Wiek musi być liczbą całkowitą z przedziału od 16 do 100.");
        }
        return age;
      } catch (NumberFormatException e) {
        System.out.println("Błąd: wiek musi być liczbą całkowitą. Spróbuj ponownie.");
      } catch (InvalidAgeException e) {
        System.out.println("Błąd: " + e.getMessage() + " Spróbuj ponownie.");
      }
    }
  }

  private static String readValidBirthDate(Scanner scanner) {
    while (true) {
      try {
        System.out.print("Podaj datę urodzenia (YYYY-MM-DD, np. 2004-05-12): ");
        String dateText = scanner.nextLine().trim();
        LocalDate.parse(dateText, DATE_FORMATTER);
        return dateText;
      } catch (DateTimeParseException e) {
        System.out.println("Błąd: niepoprawna data urodzenia. Użyj formatu YYYY-MM-DD (np. 2004-05-12). Spróbuj ponownie.");
      }
    }
  }
}