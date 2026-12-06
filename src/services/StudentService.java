package services;

import config.DataBaseConfig;
import entities.Student;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class StudentService {
    private DataBaseConfig db = new DataBaseConfig();
    private ResultSet rs;
    private int ok;

    public int create(Student s){
        String sql="INSERT INTO student VALUES(NULL,?,?,?)";
        try{
            db.initPrepare(sql);
            db.getPstm().setString(1,s.getFullname());
            db.getPstm().setString(2,s.getEmail());
            db.getPstm().setDouble(3,s.getAverage());
            ok=db.executeMaj();
            db.close();
        }catch (Exception e){
            e.printStackTrace();
        }
        return ok;
    }

    public List<Student> list(){
        List<Student> students = new ArrayList<>();
        String sql="SELECT * FROM student ORDER BY fullname";
        try {
            db.initPrepare(sql);
            rs = db.executeSelect();
            while (rs.next()){
                Student s = new Student();
                s.setId(rs.getInt(1));
                s.setFullname(rs.getString("fullname"));
                s.setEmail(rs.getString(3));
                s.setAverage(rs.getDouble("average"));
                students.add(s);
            }
            db.close();

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return students;
    }
}
