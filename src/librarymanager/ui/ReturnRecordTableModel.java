package librarymanager.ui;

import librarymanager.model.BorrowRecord;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;


public class ReturnRecordTableModel extends AbstractTableModel {

    private final String[] columns = {"Mã SV", "Tên SV", "ID Sách", "Tên Sách", "Ngày Mượn", "Số lượng", "Trạng thái"};
    private final List<BorrowRecord> source;
    private final List<BorrowRecord> view = new ArrayList<>();

    public ReturnRecordTableModel(List<BorrowRecord> source) {
        this.source = source;
        rebuildView();
    }

    private void rebuildView() {
        view.clear();
        if (source == null) {
            return;
        }
        for (BorrowRecord r : source) {
            if (r.isReturned()) {
                view.add(r);
            }
        }
    }

    public void refresh() {
        rebuildView();
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return view.size();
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
    public Object getValueAt(int rowIndex, int columnIndex) {
        BorrowRecord r = view.get(rowIndex);
        switch (columnIndex) {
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
                return r.isReturned() ? "Đã trả" : "Đang mượn";
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return false;
    }
}
