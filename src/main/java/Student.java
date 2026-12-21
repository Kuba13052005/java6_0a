public class Student {
  private String albumNumber;
  private String name;
  private String surname;
  private int age;
  private String birthDate;

  public Student(String albumNumber, String name, String surname, int age, String birthDate) {
    this.albumNumber = albumNumber;
    this.name = name;
    this.surname = surname;
    this.age = age;
    this.birthDate = birthDate;
  }

  public String GetAlbumNumber() { return albumNumber; }
  public String GetName() { return name; }
  public String GetSurname() { return surname; }
  public int GetAge() { return age; }
  public String GetBirthDate() { return birthDate; }

  public void SetAge(int age) { this.age = age; }

  public String ToString() {
    return albumNumber + " " + name + " " + surname + " " + Integer.toString(age) + " " + birthDate;
  }

  public static Student Parse(String str) {
    String[] data = str.trim().split(" ");
    if (data.length != 5) {
      return new Student("ParseError", "ParseError", "ParseError", -1, "ParseError");
    }
    try {
      return new Student(data[0], data[1], data[2], Integer.parseInt(data[3]), data[4]);
    } catch (NumberFormatException e) {
      return new Student("ParseError", "ParseError", "ParseError", -1, "ParseError");
    }
  }
}S