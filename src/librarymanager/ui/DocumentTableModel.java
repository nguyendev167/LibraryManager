package librarymanager.ui;

import librarymanager.model.*;
import java.util.List;
import javax.swing.table.AbstractTableModel;

public class DocumentTableModel extends AbstractTableModel {

    private final String[] columns = {"ID", "Title", "Author", "Genre", "Publisher", "Quantity"};
    private final java.util.List<Document> data;

    public DocumentTableModel(java.util.List<Document> docs) {
        this.data = docs;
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
        Document d = data.get(row);
        if (d instanceof Book) {
            Book b = (Book) d;
            switch (col) {
                case 0:
                    return b.getId();
                case 1:
                    return b.getTitle();
                case 2:
                    return b.getAuthor();
                case 3:
                    return b.getGenre();
                case 4:
                    return b.getPublisher();
                case 5:
                    return b.getQuantity();
            }
        }
        return null;
    }

    @Override
    public boolean isCellEditable(int r, int c) {
        return false;
    }

    public Document getAt(int row) {
        return data.get(row);
    }

    public void fireAll() {
        fireTableDataChanged();
    }
}
