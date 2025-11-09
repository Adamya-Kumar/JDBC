import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.util.Scanner;

public class BatchProccessing {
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
            Connection connection= DriverManager.getConnection(url,username,password);
           Statement statement=connection.createStatement();
           Scanner input=new Scanner(System.in);
           while(true){
               System.out.print("Enter the Id: ");
               int id=input.nextInt();
               System.out.print("Enter the name: ");
               String name=input.next();
               System.out.println("Enter the age: ");
               int age=input.nextInt();
               System.out.println("Enter the marks ");
                double marks=input.nextDouble();
                String query=String.format("INSERT INTO students(id,name,age,marks) VALUES(%d,'%s',%d,%f)",id,name,age,marks);
                statement.addBatch(query);
               System.out.print("You what to enter more data (Y/N): ");
               String choose=input.next();
                if(choose.toUpperCase().equals("N")){
                    break;
                }
           }
           int[] result=statement.executeBatch();

           for(int i=0;i<result.length;i++){
               if(result[i] == 0){
                   System.out.println("Query: "+(i+1)+" execution failed...");
               }else{
                   System.out.println("Query: "+(i+1)+" executed successfully...");
               }
           }
        }catch (Exception e){
            System.out.println(e.getMessage());
        }
    }
}
