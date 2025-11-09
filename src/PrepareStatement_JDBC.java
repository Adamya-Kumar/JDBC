import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class PrepareStatement_JDBC {
    private static final String url="jdbc:mysql://127.0.0.1:3306/student";
    private static final String username="root";
    private static final String password="0000";

    public static void main(String[] args) {
        try{
            Class.forName("com.mysql.cj.jdbc.Driver");
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
        try{
            String type="Insert";
           String preparedQuery="INSERT INTO students(id,name,age,marks) VALUES(?,?,?,?)";
            Connection connection= DriverManager.getConnection(url,username,password);
            PreparedStatement preparedStatement=connection.prepareStatement(preparedQuery);
            preparedStatement.setInt(1,679);
            preparedStatement.setString(2,"pinke");
            preparedStatement.setInt(3,86);
            preparedStatement.setDouble(4,87.9);
            int rowsEffected=preparedStatement.executeUpdate();
            if(rowsEffected>0){
                System.out.printf("%s is successfully",type);
            }else{
                System.out.printf("%s not working...",type);
            }

        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
