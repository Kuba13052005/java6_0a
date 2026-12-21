import java.io.IOException;
import java.util.Collection;
import java.util.Scanner;

class Main {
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
      System.out.println("0. Wyjście");
      System.out.print("Wybierz opcję: ");

      String choice = scanner.nextLine().trim();

      try {
        switch (choice) {
          case "1":
            System.out.print("Podaj numer albumu: ");
            String albumNumber = scanner.nextLine().trim().replace(" ", "-");
            if (albumNumber.isEmpty()) {
              System.out.println("Numer albumu nie może być pusty.");
              break;
            }
            System.out.print("Podaj imię studenta: ");
            String name = scanner.nextLine().trim().replace(" ", "-");
            System.out.print("Podaj nazwisko studenta: ");
            String surname = scanner.nextLine().trim().replace(" ", "-");
            System.out.print("Podaj wiek studenta: ");
            int age = Integer.parseInt(scanner.nextLine().trim());
            System.out.print("Podaj datę urodzenia (np. 2004-05-12): ");
            String birthDate = scanner.nextLine().trim().replace(" ", "-");

            if (s.addStudent(new Student(albumNumber, name, surname, age, birthDate))) {
              System.out.println("Dodano studenta do bazy.");
            } else {
              System.out.println("Błąd: student o takim numerze albumu już istnieje.");
            }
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
            System.out.print("Podaj nowy wiek: ");
            int newAge = Integer.parseInt(scanner.nextLine().trim());
            if (s.updateStudentAgeByAlbumNumber(updAlbum, newAge)) {
              System.out.println("Zaktualizowano wiek studenta.");
            } else {
              System.out.println("Nie znaleziono studenta o podanym numerze albumu.");
            }
            break;

          case "0":
            running = false;
            System.out.println("Zamykanie programu...");
            break;

          default:
            System.out.println("Nieprawidłowa opcja. Wybierz 1, 2, 3, 4, 5 lub 0.");
        }
      } catch (IOException e) {
        System.out.println("Błąd operacji na pliku: " + e.getMessage());
      } catch (NumberFormatException e) {
        System.out.println("Wiek musi być liczbą całkowitą.");
      }
    }

    scanner.close();
  }
}