import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;

public class Service {

  public boolean addStudent(Student student) throws IOException {
    if (findStudentByAlbumNumber(student.GetAlbumNumber()) != null) {
      return false;
    }
    FileWriter f = new FileWriter("db.txt", true);
    BufferedWriter b = new BufferedWriter(f);
    b.append(student.ToString());
    b.newLine();
    b.close();
    return true;
  }

  public Collection<Student> getStudents() throws IOException {
    ArrayList<Student> ret = new ArrayList<Student>();
    File file = new File("db.txt");
    if (!file.exists()) {
      return ret;
    }
    FileReader f = new FileReader(file);
    BufferedReader reader = new BufferedReader(f);
    String line;
    while ((line = reader.readLine()) != null) {
      if (line.trim().isEmpty()) {
        continue;
      }
      ret.add(Student.Parse(line));
    }
    reader.close();
    return ret;
  }

  public Student findStudentByAlbumNumber(String albumNumber) throws IOException {
    Collection<Student> students = this.getStudents();
    for (Student current : students) {
      if (current.GetAlbumNumber().equalsIgnoreCase(albumNumber)) {
        return current;
      }
    }
    return null;
  }

  private void saveAllStudents(Collection<Student> students) throws IOException {
    FileWriter f = new FileWriter("db.txt", false);
    BufferedWriter b = new BufferedWriter(f);
    for (Student s : students) {
      b.write(s.ToString());
      b.newLine();
    }
    b.close();
  }

  public boolean removeStudentByAlbumNumber(String albumNumber) throws IOException {
    Collection<Student> students = this.getStudents();
    ArrayList<Student> updated = new ArrayList<Student>();
    boolean removed = false;

    for (Student current : students) {
      if (!removed && current.GetAlbumNumber().equalsIgnoreCase(albumNumber)) {
        removed = true;
      } else {
        updated.add(current);
      }
    }

    if (removed) {
      saveAllStudents(updated);
    }
    return removed;
  }

  public boolean updateStudentAgeByAlbumNumber(String albumNumber, int newAge) throws IOException {
    Collection<Student> students = this.getStudents();
    boolean updated = false;

    for (Student current : students) {
      if (current.GetAlbumNumber().equalsIgnoreCase(albumNumber)) {
        current.SetAge(newAge);
        updated = true;
        break;
      }
    }

    if (updated) {
      saveAllStudents(students);
    }
    return updated;
  }

  public Collection<Student> filterStudentsByAgeRange(int minAge, int maxAge) throws IOException {
    Collection<Student> students = this.getStudents();
    ArrayList<Student> filtered = new ArrayList<Student>();

    for (Student current : students) {
      if (current.GetAge() >= minAge && current.GetAge() <= maxAge) {
        filtered.add(current);
      }
    }

    return filtered;
  }
}