package entities;

public class Student {
    private int id;
    private String fullname;
    private String email;
    private double average;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullname() {
        return fullname;
    }

    public void setFullname(String fullname) {
        this.fullname = fullname;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public double getAverage() {
        return average;
    }

    public void setAverage(double average) {
        this.average = average;
    }
    @Override
    public String toString() {
        return "Student{" + "id=" + id  + ", fullname=" + fullname + ", email=" + email + ", average=" + average + '}';
    }
}
