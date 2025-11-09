import java.sql.*;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    private static final String url="jdbc:mysql://127.0.0.1:3306/student";
    private static final String username="root";
    private static final String password="0000";

    public static void main(String[] args) {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch (Exception e){
            System.out.println(e.getMessage());
        }

        try {
            Connection connect= DriverManager.getConnection(url,username,password);
            String query=String.format("INSERT INTO students(id,name,age,marks) VALUES(?,?,?,?);");
            PreparedStatement preparedStatement=connect.prepareStatement(query);
            preparedStatement.setInt(1,999);
            preparedStatement.setString(2,"adamya");
            preparedStatement.setInt(3,23);
            preparedStatement.setDouble(4,90.7);
                int rowsAffected=preparedStatement.executeUpdate();
                if(rowsAffected > 0){
                    System.out.println("Insert is sucessfully");
                }else{
                    System.out.println("Not Working");
                }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}