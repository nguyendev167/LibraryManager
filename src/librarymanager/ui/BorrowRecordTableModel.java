package librarymanager.ui;

import librarymanager.model.*;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class BorrowRecordTableModel extends AbstractTableModel {

    private final String[] columns = {"Mã SV", "Tên SV", "ID Sách", "Tên Sách", "Ngày Mượn", "Số lượng", "Số Ngày Mượn", "Hạn Trả", "Trạng thái"};
    private final List<BorrowRecord> data;

    public BorrowRecordTableModel(List<BorrowRecord> data) {
        this.data = data;
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columns.length;
    }

    @Override
    public String getColumnName(int c) {
        return columns[c];
    }

    @Override
    public Object getValueAt(int row, int col) {
        BorrowRecord r = data.get(row);
        switch (col) {
            case 0:
                return r.getStudentId();
            case 1:
                return r.getStudentName();
            case 2:
                return r.getDocumentId();
            case 3:
                return r.getDocumentTitle();
            case 4:
                return r.getBorrowDate();
            case 5:
                return r.getQuantity();
            case 6:
                return r.getRequestedDays() > 0 ? r.getRequestedDays() : "-";
            case 7:
                return r.getDueDate() == null ? "-" : r.getDueDate();
            case 8:
                if (r.isReturned()) {
                    return "Đã trả";
                }
                if (r.getStatus() == null) {
                    return "unknown";
                }
                switch (r.getStatus()) {
                    case APPROVED:
                        return "Đang mượn";
                    case PENDING:
                        return "Chờ duyệt";
                    case REJECTED:
                        return "Bị từ chối";
                    case CLOSED:
                        return "Đã Trả";
                }
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return false;
    }

    public void fireAll() {
        fireTableDataChanged();
    }
}
