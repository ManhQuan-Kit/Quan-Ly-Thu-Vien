package BUS;

import java.util.ArrayList;
import javax.swing.JOptionPane;

import DAL.TacGiaDAL;
import DTO.TacGiaDTO;

public class TacGiaBUS {

	// Danh sách tạm các tác giả (chưa sử dụng)
	// private ArrayList<TacGiaDTO> listncc = new ArrayList<TacGiaDTO>();

	// Đối tượng truy xuất dữ liệu từ tầng DAL
	TacGiaDAL tg = new TacGiaDAL();

	// Lấy danh sách tác giả từ DAL
	public ArrayList<TacGiaDTO> getdanhsachtacgia() {
		return TacGiaDAL.getdanhsachtacgia();
	}

	// Hiển thị thông báo bằng JOptionPane
	public void showmess(String s) {
		JOptionPane.showMessageDialog(null, s);
	}

	// Thêm tác giả mới vào cơ sở dữ liệu
	public int themtacgia(TacGiaDTO tacgia) {
		// Kiểm tra dữ liệu đầu vào
		if (tacgia.getTenTacGia().isEmpty()) {
			showmess("Tên tác giả không được để trống");
			return -1;
		}
		if (tacgia.getNamSinh().isEmpty()) {
			showmess("Năm sinh không được để trống");
			return -1;
		}
		if (tacgia.getQueQuan().isEmpty()) {
			showmess("Quê quán không được để trống");
			return -1;
		}

		// Gọi phương thức thêm từ DAL
		if (TacGiaDAL.themtacgia(tacgia) > 0) {
			showmess("Thêm thành công");
			return 1;
		}
		showmess("Thêm thất bại");
		return -1;
	}

	// Sửa thông tin tác giả
	public int suatacgia(TacGiaDTO tacgia) {
		// Kiểm tra dữ liệu
		if (tacgia.getTenTacGia().isEmpty()) {
			showmess("Tên tác giả không được để trống");
			return -1;
		}
		if (tacgia.getNamSinh().isEmpty()) {
			showmess("Năm sinh không được để trống");
			return -1;
		}
		if (tacgia.getQueQuan().isEmpty()) {
			showmess("Quê quán không được để trống");
			return -1;
		}

		// Gọi DAL để cập nhật dữ liệu
		if (TacGiaDAL.suatacgia(tacgia) > 0) {
			showmess("Sửa thành công");
			return 1;
		}
		showmess("Sửa thất bại");
		return -1;
	}

	// Xoá (mềm) một tác giả
	public int xoatacgia(TacGiaDTO tacgia) {
		if (TacGiaDAL.xoatacgia(tacgia) > 0) {
			showmess("Xoá thành công");
			return 1;
		}
		showmess("Xoá thất bại");
		return -1;
	}

	// Tìm tác giả theo mã
	public TacGiaDTO timtacgia(int ma) {
		return tg.timtacgia(ma);
	}

	// Singleton pattern: chỉ tạo một đối tượng duy nhất của TacGiaBUS
	public static TacGiaBUS iBus = null;

	public static TacGiaBUS gI() {
		if (iBus == null) {
			iBus = new TacGiaBUS();
		}
		return iBus;
	}
}
