package DAL;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;

import javax.swing.JOptionPane;

import DTO.DocGia;
import DTO.LoaisachDTO;

public class DocGiaDAL {

	// Lấy danh sách độc giả có trạng thái đang hoạt động (trangthai = 1)
	public static ArrayList<DocGia> getdanhsachdocgia() {
		try {
			String sql = "select * from docgia where trangthai =1";
			Connection conn = DBConnect.getConnection();
			PreparedStatement stmt = conn.prepareStatement(sql);
			ResultSet rs = stmt.executeQuery();

			ArrayList<DocGia> dsl = new ArrayList<>();
			while (rs.next()) {
				DocGia ke = new DocGia();
				ke.setMaDocGia(rs.getInt(1));
				ke.setDiachi(rs.getString(4));
				ke.setTenDocGia(rs.getString(2));
				ke.setGioiTinh(rs.getString(3));
				ke.setSdt(rs.getString(5));
				dsl.add(ke);
			}
			return dsl;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	// Thêm một độc giả mới vào bảng docgia
	public static int themdocgia(DocGia ke) {
		int i = -1;
		String sql = "insert into docgia (tendocgia,gioitinh,diachi,sdt,trangthai) values(?,?,?,?,?)";
		try {
			Connection conn = DBConnect.getConnection();
			PreparedStatement pstm = conn.prepareStatement(sql);
			pstm.setString(1, ke.getTenDocGia());
			pstm.setString(2, ke.getGioiTinh());
			pstm.setString(3, ke.getDiachi());
			pstm.setString(4, ke.getSdt());
			pstm.setInt(5, 1); // 1 = còn hoạt động
			i = pstm.executeUpdate();
			conn.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}

	// Cập nhật thông tin độc giả dựa vào mã độc giả
	public static int suadocgia(DocGia ke) {
		int i = -1;
		String sql = "update docgia set tendocgia = ?,diachi =? ,gioitinh = ?,sdt = ? where madocgia = ?";
		try {
			Connection conn = DBConnect.getConnection();
			PreparedStatement pstm = conn.prepareStatement(sql);
			pstm.setString(1, ke.getTenDocGia());
			pstm.setString(2, ke.getDiachi());
			pstm.setString(3, ke.getGioiTinh());
			pstm.setString(4, ke.getSdt());
			pstm.setInt(5, ke.getMaDocGia());
			i = pstm.executeUpdate();
			conn.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}

	// Xóa độc giả (xóa mềm): cập nhật trạng thái = 0 (ngưng hoạt động)
	public static int xoadocgia(DocGia ke) {
		int i = -1;
		String sql = "update docgia set trangthai = 0 where madocgia = ?";
		try {
			Connection conn = DBConnect.getConnection();
			PreparedStatement pstm = conn.prepareStatement(sql);
			pstm.setInt(1, ke.getMaDocGia());
			i = pstm.executeUpdate();
			conn.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}

	// Tìm thông tin một độc giả theo mã (và có trạng thái còn hoạt động)
	public DocGia timdocgia(int ma) {
		String sql = "select * from docgia where madocgia = ? and trangthai = 1 ";
		DocGia docgia = new DocGia();
		try {
			Connection conn = DBConnect.getConnection();
			PreparedStatement ps = conn.prepareStatement(sql);
			ps.setInt(1, ma);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				docgia.setMaDocGia(rs.getInt(1));
				docgia.setDiachi(rs.getString(4));
				docgia.setTenDocGia(rs.getString(2));
				docgia.setGioiTinh(rs.getString(3));
				docgia.setSdt(rs.getString(5));
			}
			return docgia;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}
}
