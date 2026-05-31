import java.sql.*;
public class ListTables {
  public static void main(String[] args) throws Exception {
    try (Connection c = DriverManager.getConnection("jdbc:mysql://localhost:3306/webkhoahocon?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true", "root", "123456")) {
      try (Statement s = c.createStatement(); ResultSet rs = s.executeQuery("SHOW TABLES")) {
        while (rs.next()) System.out.println(rs.getString(1));
      }
    }
  }
}
