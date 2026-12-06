package config;

import java.sql.*;

public class DataBaseConfig {
    // pour la connexion a la bd
    private Connection cnx;
    //pour la preparation des requetes
    private PreparedStatement pstm;
    //pour le resultat des requetes de type select
    private ResultSet rs;
    //pour le resultat des requêtes (insert into, update,delete)
    private int ok;

    public void connect(){
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            cnx = DriverManager.getConnection(
                    Constants.URL,
                    Constants.USERNAME,
                    Constants.PASSWORD
            );
            System.out.println("Connected to database successfully");
        }catch (SQLException e){
            e.printStackTrace();
        }catch (ClassNotFoundException e){
            throw new RuntimeException(e);
        }
    }

    public void initPrepare(String sql){
        try{
            connect();
        pstm = cnx.prepareStatement(sql);

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public ResultSet executeSelect(){
        rs=null;
        try{
            rs = pstm.executeQuery();
        }catch (SQLException e){
            e.printStackTrace();
        }
        return rs;
    }

    public int executeMaj(){
        try {
            ok = pstm.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return ok;
    }
    public PreparedStatement getPstm(){
        return pstm;
    }
    public void close(){
        try {
            if (cnx != null) {
                cnx.close();
            }
        } catch (SQLException e) {}
    }
}
