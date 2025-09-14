package GUI;

import java.awt.EventQueue;
import javax.swing.*;
import java.awt.event.*;
import java.sql.Connection;
import java.sql.Statement;
import java.security.MessageDigest;
import java.awt.Font;
import java.awt.Color;

import DAL.DBConnect;

public class TaiKhoan extends JDialog {
	private JTextField txtusername;
	private JTextField txtpass;
	private JTextField txtquyen;

	public static void main(String[] args) {
		EventQueue.invokeLater(() -> {
			try {
				TaiKhoan frame = new TaiKhoan();
				frame.setVisible(true);
			} catch (Exception e) {
				e.printStackTrace();
			}
		});
	}

	public TaiKhoan() {
		setBounds(100, 100, 621, 455);
		setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
		getContentPane().setLayout(null);

		JLabel UserName = new JLabel("UserName");
		UserName.setFont(new Font("Tahoma", Font.BOLD, 15));
		UserName.setBounds(82, 61, 93, 39);
		getContentPane().add(UserName);

		txtusername = new JTextField(20);
		txtusername.setFont(new Font("Tahoma", Font.PLAIN, 15));
		txtusername.setBounds(206, 61, 284, 39);
		getContentPane().add(txtusername);
		txtusername.setColumns(10);

		JLabel lblPass = new JLabel("Pass");
		lblPass.setFont(new Font("Tahoma", Font.BOLD, 15));
		lblPass.setBounds(82, 140, 93, 39);
		getContentPane().add(lblPass);

		txtpass = new JPasswordField(20);
		txtpass.setFont(new Font("Tahoma", Font.PLAIN, 15));
		txtpass.setBounds(206, 141, 284, 39);
		getContentPane().add(txtpass);

		JLabel lblNewLabel = new JLabel("Quyền");
		lblNewLabel.setFont(new Font("Tahoma", Font.BOLD, 15));
		lblNewLabel.setBounds(82, 223, 68, 32);
		getContentPane().add(lblNewLabel);

		txtquyen = new JTextField();
		txtquyen.setFont(new Font("Tahoma", Font.PLAIN, 15));
		txtquyen.setBounds(206, 221, 284, 39);
		getContentPane().add(txtquyen);
		txtquyen.setColumns(10);

		JButton btnLuu = new JButton("Lưu");
		btnLuu.setFont(new Font("Tahoma", Font.BOLD, 15));
		btnLuu.setBounds(266, 309, 97, 39);
		getContentPane().add(btnLuu);

		JLabel lblTitle = new JLabel("THÊM TÀI KHOẢN");
		lblTitle.setForeground(Color.RED);
		lblTitle.setFont(new Font("Tahoma", Font.BOLD, 15));
		lblTitle.setBounds(241, 0, 162, 45);
		getContentPane().add(lblTitle);

		setLocationRelativeTo(null);

		// Sự kiện khi bấm nút Lưu
		btnLuu.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				try {
					int idtaikhoan = MainFrame.idtaikhoan;
					String user = txtusername.getText().trim();
					String rawPass = txtpass.getText().trim();
					String quyenStr = txtquyen.getText().trim();

					// Kiểm tra dữ liệu nhập
					if (user.isEmpty() || rawPass.isEmpty() || quyenStr.isEmpty()) {
						JOptionPane.showMessageDialog(null, "Vui lòng nhập đầy đủ thông tin.");
						return;
					}

					int quyen = Integer.parseInt(quyenStr);
					String hashedPass = toSHA256(rawPass); // 🔐 HASH password

					// Tạo câu lệnh SQL
					String sql = "INSERT INTO taikhoan VALUES('" + idtaikhoan + "','" + user + "','" + hashedPass + "', '" + quyen + "')";

					// Thực thi
					Connection conn = DBConnect.getConnection();
					Statement stm = conn.createStatement();
					int i = stm.executeUpdate(sql);

					if (i > 0) {
						JOptionPane.showMessageDialog(null, "Thêm Tài Khoản Thành Công");
						setVisible(false);
					}

				} catch (NumberFormatException ex) {
					JOptionPane.showMessageDialog(null, "Quyền phải là số nguyên.");
				} catch (Exception e) {
					JOptionPane.showMessageDialog(null, "Nhân viên này đã có tài khoản! Nếu quên mật khẩu vui lòng liên hệ quản trị viên.");
					e.printStackTrace();
				}
			}
		});
	}

	// 🔐 Hàm hash SHA-256
	private String toSHA256(String password) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(password.getBytes("UTF-8"));
			StringBuilder hexString = new StringBuilder();
			for (byte b : hash) {
				hexString.append(String.format("%02x", b));
			}
			return hexString.toString();
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
