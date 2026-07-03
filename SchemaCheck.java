import java.sql.*;
public class SchemaCheck {
  public static void main(String[] args) throws Exception {
    String url = "jdbc:mysql://localhost:3307/db_hospital?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    String user = "root";
    String pass = "";
    try (Connection conn = DriverManager.getConnection(url, user, pass)) {
      ResultSet rs = conn.getMetaData().getColumns(null, null, "tbbillings", null);
      while (rs.next()) {
        System.out.println(rs.getString("COLUMN_NAME"));
      }
    }
  }
}
