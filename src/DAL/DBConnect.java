package DAL;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Properties;

import javax.swing.JOptionPane;

import com.mysql.jdbc.Driver;

import DTO.LoaisachDTO;

public class DBConnect {

	// Đường dẫn kết nối đến cơ sở dữ liệu MySQL (CSDL: qltv, có hỗ trợ unicode cho tiếng Việt)
	public static String DB_URL = "jdbc:mysql://localhost:3306/qltv?useUnicode=true&characterEncoding=utf-8";

	// Tên người dùng đăng nhập MySQL
	public static String USER_NAME = "root";

	// Mật khẩu của tài khoản MySQL
	public static String PASSWORD = "";

	// Đối tượng kết nối đến CSDL
	public static Connection conn = null;

	// Phương thức tĩnh để lấy kết nối tới CSDL
	public static Connection getConnection() {
		Connection conn = null;
		try {
			// Nạp driver MySQL
			Class.forName("com.mysql.jdbc.Driver");

			// Tạo kết nối tới CSDL với URL, tài khoản và mật khẩu
			conn = DriverManager.getConnection(DB_URL, USER_NAME, PASSWORD);
			// System.out.println("connect successfully!");
		} catch (Exception ex) {
			// Nếu kết nối thất bại, in thông báo lỗi
			System.out.println("connect failure!");
			ex.printStackTrace();
		}
		return conn;
	}

	// Hàm khởi tạo DBConnect – tạo kết nối bằng đối tượng Driver và Properties
	public DBConnect() {
		Properties pro = new Properties();
		pro.put("user", USER_NAME);
		pro.put("password", PASSWORD);
		try {
			// Khởi tạo driver MySQL
			com.mysql.jdbc.Driver driver = new Driver();

			// Kết nối đến CSDL với thông tin trong pro
			conn = driver.connect(DB_URL, pro);
		} catch (SQLException ex) {
			// Nếu lỗi thì hiện thông báo và thoát chương trình
			JOptionPane.showMessageDialog(null, "Không thể kết nối tới csdl");
			System.exit(0);
		}
	}
}
