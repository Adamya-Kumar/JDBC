import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class Statment_JDBC {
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
            String typeOpt="delete";
//            String query="SELECT * FROM students WHERE id=999";
//            String query=String.format("INSERT INTO students (id,name,age,marks) VALUES(%d,'%s',%d,%.2f)",89,"Jhon",45,98.76);
//            String query="UPDATE students SET marks=99.98 WHERE id=999";
            String query="DELETE FROM students WHERE id=999";
            Connection connection= DriverManager.getConnection(url,username,password);
            Statement statement=connection.createStatement();
            //select opration
//            ResultSet resultSet=statement.executeQuery(query);
//                while(resultSet.next()){
//                    int id=resultSet.getInt("id");
//                    String name=resultSet.getString("name");
//                    int age=resultSet.getInt("age");
//                    double marks=resultSet.getDouble("marks");
//                    System.out.printf("%d %s %d %.2f",id,name,age,marks);
//                }

                //insert,delete,update operation
           int rowEffected=statement.executeUpdate(query);
           if(rowEffected>0){
               System.out.printf("%s successfully",typeOpt);
           }else{
               System.out.printf("%s not found",typeOpt);
           }

        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
