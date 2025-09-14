package BUS;

import java.security.MessageDigest;
import java.util.ArrayList;

import DAL.TaiKhoanDAL;
import DTO.TaiKhoan;

public class TaiKhoanBus {
	private TaiKhoanDAL TAIKHOAN = new TaiKhoanDAL();
	private ArrayList<TaiKhoan> listTAIKHOAN = new ArrayList<>();

	// 🔐 Hàm hash mật khẩu SHA-256
	private String toSHA256(String password) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hashBytes = md.digest(password.getBytes("UTF-8"));
			StringBuilder sb = new StringBuilder();
			for (byte b : hashBytes) {
				sb.append(String.format("%02x", b));
			}
			return sb.toString();
		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	// 📌 Lấy danh sách tài khoản
	public ArrayList<TaiKhoan> getDanhSachTL() {
		return TAIKHOAN.getdanhsachTK();
	}

	// 📌 Thêm tài khoản mới (hash password trước khi lưu)
	public boolean themTaiKhoan(TaiKhoan tk) {
		tk.setPassword(toSHA256(tk.getPassword()));
		return true;
	}

	// 📌 Đăng nhập – so sánh với password đã hash
	public boolean dangNhap(String username, String passwordNhap) {
		String hashed = toSHA256(passwordNhap);
		ArrayList<TaiKhoan> list = TAIKHOAN.getdanhsachTK();
		return list.stream().anyMatch(tk -> tk.getUsername().equals(username) && tk.getPassword().equals(hashed));
	}
}
