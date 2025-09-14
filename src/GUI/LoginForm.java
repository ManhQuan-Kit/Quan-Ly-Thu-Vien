package GUI;

import java.awt.EventQueue;
import javax.swing.*;
import java.awt.event.*;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.prefs.Preferences;
import java.awt.Color;
import java.awt.Font;
import javax.swing.border.MatteBorder;
import java.awt.event.MouseMotionListener;
import java.awt.event.MouseEvent;

import BUS.TaiKhoanBus;
import DTO.TaiKhoan;

public class LoginForm extends JFrame {

	public Preferences pref = Preferences.userRoot().node("Rememberme");
	public static int quyen;
	public static boolean isdangnhap = true;
	public static boolean dangnhap = false;
	public static String username = "";
	public static ArrayList<TaiKhoan> taikhoan = null;

	public void loadtaikhoan() {
		taikhoan = null;
		TaiKhoanBus bus = new TaiKhoanBus();
		taikhoan = bus.getDanhSachTL();
		for (TaiKhoan taiKhoan2 : taikhoan) {
			System.out.println("Tài Khoản :" + taiKhoan2.getUsername().trim());
			System.out.println("Mật Khẩu :" + taiKhoan2.getPassword().trim());
		}
	}

	private int x_mouse;
	private int y_mouse;
	private JTextField txtUser;
	private JPasswordField txtPass;

	public LoginForm() {
		setUndecorated(true);
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		setBounds(100, 100, 708, 550);
		JPanel contentPane = new JPanel();
		setContentPane(contentPane);
		contentPane.setLayout(null);

		JPanel panel = new JPanel();
		panel.setBounds(0, 0, 765, 590);
		contentPane.add(panel);
		panel.setLayout(null);

		JLabel lblNewLabel_1 = new JLabel("LOGIN");
		lblNewLabel_1.setForeground(Color.WHITE);
		lblNewLabel_1.setFont(new Font("Consolas", Font.BOLD, 30));
		lblNewLabel_1.setBounds(468, 59, 107, 58);
		panel.add(lblNewLabel_1);

		JLabel lblUser = new JLabel("UserName");
		lblUser.setFont(new Font("Consolas", Font.BOLD, 20));
		lblUser.setForeground(Color.WHITE);
		lblUser.setBounds(378, 149, 107, 58);
		panel.add(lblUser);

		JLabel lblPass = new JLabel("PassWord");
		lblPass.setFont(new Font("Consolas", Font.BOLD, 20));
		lblPass.setForeground(Color.WHITE);
		lblPass.setBounds(378, 220, 107, 58);
		panel.add(lblPass);

		txtUser = new JTextField();
		txtUser.setBorder(new MatteBorder(0, 0, 2, 0, new Color(0, 0, 128)));
		txtUser.setForeground(Color.WHITE);
		txtUser.setFont(new Font("Consolas", Font.BOLD, 18));
		txtUser.setBackground(new Color(206, 182, 149));
		txtUser.setBounds(476, 161, 170, 35);
		panel.add(txtUser);
		txtUser.setColumns(10);

		txtPass = new JPasswordField();
		txtPass.setForeground(Color.WHITE);
		txtPass.setFont(new Font("Consolas", Font.BOLD, 18));
		txtPass.setBackground(new Color(206, 182, 149));
		txtPass.setBorder(new MatteBorder(0, 0, 2, 0, new Color(0, 0, 128)));
		txtPass.setBounds(478, 232, 170, 35);
		panel.add(txtPass);

		JButton btnLogin = new JButton("LOGIN");
		btnLogin.setBounds(468, 325, 119, 58);
		panel.add(btnLogin);

		JLabel lblexit = new JLabel("");
		lblexit.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent arg0) {
				System.exit(0);
			}
		});
		lblexit.setIcon(new ImageIcon("img\\Delete.png"));
		lblexit.setBounds(613, 44, 35, 35);
		panel.add(lblexit);
		setSize(662, 588);

		JCheckBox checkboxrm = new JCheckBox("Remember Me");
		checkboxrm.setForeground(Color.WHITE);
		checkboxrm.setBackground(new Color(0, 0, 0, 0));
		checkboxrm.setFont(new Font("Consolas", Font.BOLD, 18));
		checkboxrm.setBounds(372, 291, 203, 25);
		panel.add(checkboxrm);

		JLabel lblBackground = new JLabel("");
		lblBackground.setIcon(new ImageIcon("img\\loginform.png"));
		lblBackground.setBounds(-25, -12, 691, 628);
		panel.add(lblBackground);

		setBackground(new Color(0, 0, 0, 0));
		panel.setBackground(new Color(0, 0, 0, 0));
		setLocationRelativeTo(null);
		addEvent();
		loadtaikhoan();

		// Tự động điền nếu có remember
		txtUser.setText(pref.get("Email", ""));
		txtPass.setText(pref.get("Password", ""));

		btnLogin.addActionListener(new ActionListener() {
			public void actionPerformed(ActionEvent arg0) {
				String inputUsername = txtUser.getText().trim();
				String inputPassword = toSHA256(txtPass.getText().trim()); // HASH password

				if (checkboxrm.isSelected()) {
					pref.put("Email", inputUsername);
					pref.put("Password", txtPass.getText().trim()); // Nếu muốn bảo mật hơn thì lưu bản hash
				}

				for (TaiKhoan taiKhoan2 : taikhoan) {
					if (taiKhoan2.getUsername().trim().equals(inputUsername)
							&& taiKhoan2.getPassword().trim().equals(inputPassword)) {

						JOptionPane.showMessageDialog(contentPane, "Đăng Nhập Thành Công");
						isdangnhap = true;
						dangnhap = true;
						setVisible(false);
						username = taiKhoan2.getUsername();
						if (MainFrame.isdangxuat) {
							new MainFrame().setVisible(true);
						}
						return;
					}
				}

				JOptionPane.showMessageDialog(contentPane, "Đăng Nhập Không Thành Công");
			}
		});
	}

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

	private void moveFrame(int x, int y) {
		this.setLocation(x - x_mouse, y - y_mouse);
	}

	public void addEvent() {
		this.addMouseMotionListener(new MouseMotionListener() {
			public void mouseMoved(MouseEvent e) {
				x_mouse = e.getX();
				y_mouse = e.getY();
			}

			public void mouseDragged(MouseEvent e) {
				moveFrame(e.getXOnScreen(), e.getYOnScreen());
			}
		});
	}
}
