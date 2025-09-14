package DAL;

import java.sql.*;
import java.util.ArrayList;
import java.util.stream.Collectors;
import javax.swing.JOptionPane;
import DTO.SachDTO;

public class SachDAL {

	// Lấy danh sách các sách đang hoạt động (trangthai = 1)
	public static ArrayList<SachDTO> getdanhsachLoai() {
		try {
			Connection conn = DBConnect.getConnection();
			Statement stmt = conn.createStatement();
			ResultSet rs = stmt.executeQuery("select * from sach where trangthai =1");

			ArrayList<SachDTO> ds = new ArrayList<>();
			while (rs.next()) {
				SachDTO ls = new SachDTO();
				// Gán dữ liệu từng cột vào đối tượng SachDTO
				ls.setMasosach(rs.getInt(1));
				ls.setTensach(rs.getString(2));
				ls.setMatacgia(rs.getInt(3));
				ls.setMaNXB(rs.getInt(4));
				ls.setMaloai(rs.getInt(5));
				ls.setNamxb(rs.getInt(6));
				ls.setSoluong(rs.getInt(7));
				ls.setGhichu(rs.getString("trangthai"));
				ls.setHinhanh(rs.getString("HinhAnh"));
				ls.setMake(rs.getInt("Make"));

				ds.add(ls);
			}
			return ds;
		} catch (Exception e) {
			JOptionPane.showMessageDialog(null, e.toString());
			return null;
		}
	}

	// Thêm sách mới vào cơ sở dữ liệu
	public static int themsach(SachDTO sach) {
		int i = -1;
		String sql = "insert into sach (tensach,MaLoai,MaNXB,MaTacGia,NamXB,SoLuong,MaKe,HinhAnh,TrangThai) values(?,?,?,?,?,?,?,?,?)";

		try (Connection conn = DBConnect.getConnection();
			 PreparedStatement pstm = conn.prepareStatement(sql)) {

			// Gán các giá trị của sách vào câu lệnh SQL
			pstm.setString(1, sach.getTensach());
			pstm.setInt(2, sach.getMaloai());
			pstm.setInt(3, sach.getMaNXB());
			pstm.setInt(4, sach.getMatacgia());
			pstm.setInt(5, sach.getNamxb());
			pstm.setInt(6, sach.getSoluong());
			pstm.setString(7, String.valueOf(sach.getMake()));
			pstm.setString(8, sach.getHinhanh());
			pstm.setInt(9, 1); // Mặc định trạng thái là 1 (đang hoạt động)

			i = pstm.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}

	// Sửa thông tin sách theo mã sách
	public static int suasach(SachDTO sach) {
		int i = -1;
		String sql = "update sach set tensach = ? , MaLoai = ?, MaNXB = ?, MaTacGia =? , NamXB =? ,SoLuong  =? ,MaKe  =? , HinhAnh =? where Masach = ?";

		try (Connection conn = DBConnect.getConnection();
			 PreparedStatement pstm = conn.prepareStatement(sql)) {

			pstm.setString(1, sach.getTensach());
			pstm.setInt(2, sach.getMaloai());
			pstm.setInt(3, sach.getMaNXB());
			pstm.setInt(4, sach.getMatacgia());
			pstm.setInt(5, sach.getNamxb());
			pstm.setInt(6, sach.getSoluong());
			pstm.setString(7, String.valueOf(sach.getMake()));
			pstm.setString(8, sach.getHinhanh());
			pstm.setInt(9, sach.getMasosach());

			i = pstm.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}

	// Xoá mềm sách (chỉ set trạng thái về 0, không xoá khỏi DB)
	public static int xoasach(SachDTO ke) {
		int i = -1;
		String sql = "update sach set TrangThai = 0 where masach = ?";
		try (Connection conn = DBConnect.getConnection();
			 PreparedStatement pstm = conn.prepareStatement(sql)) {

			pstm.setInt(1, ke.getMasosach());
			i = pstm.executeUpdate();
		} catch (Exception e) {
			e.printStackTrace();
		}
		return i;
	}

	// Lấy số lượng của một cuốn sách cụ thể
	public static int getsoluongsach(int masach) {
		try (Connection conn = DBConnect.getConnection();
			 PreparedStatement pstm = conn.prepareStatement("select soluong from sach where masach = ? and trangthai = 1")) {

			pstm.setInt(1, masach);
			ResultSet rs = pstm.executeQuery();
			if (rs.next()) {
				return rs.getInt("SoLuong");
			}
			return 0;
		} catch (Exception e) {
			return -1;
		}
	}

	// Tìm kiếm sách theo mã (nếu sách còn hoạt động)
	public SachDTO timsach(int ma) {
		SachDTO sach = new SachDTO();
		String sql = "select * from sach where masach = ? and trangthai =1";
		try (Connection conn = DBConnect.getConnection();
			 PreparedStatement ps = conn.prepareStatement(sql)) {

			ps.setInt(1, ma);
			ResultSet rs = ps.executeQuery();
			if (rs.next()) {
				// Gán dữ liệu từ kết quả truy vấn vào đối tượng sách
				sach.setMasosach(rs.getInt("Masach"));
				sach.setTensach(rs.getString("Tensach"));
				sach.setMaloai(rs.getInt("Maloai"));
				sach.setMaNXB(rs.getInt("Manxb"));
				sach.setMatacgia(rs.getInt("Matacgia"));
				sach.setNamxb(rs.getInt("Namxb"));
				sach.setSoluong(rs.getInt("soluong"));
				sach.setMake(rs.getInt("Make"));
				sach.setHinhanh(rs.getString("hinhanh"));
				sach.setGhichu(rs.getString("trangthai"));
			}
			return sach;
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
	}

	// Tính tổng số lượng của tất cả sách đang hoạt động
	public static int getsoluongallsach() {
		try (Connection conn = DBConnect.getConnection();
			 Statement stm = conn.createStatement();
			 ResultSet rs = stm.executeQuery("select soluong from sach where trangthai = 1")) {

			ArrayList<Integer> list = new ArrayList<>();
			while (rs.next()) {
				list.add(rs.getInt("soluong"));
			}
			// Dùng lambda để tính tổng
			return list.stream().mapToInt(Integer::intValue).sum();
		} catch (Exception e) {
			return -1;
		}
	}
}
