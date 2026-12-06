package ma.project.dentalTech.mvc.ui.palette.tables.models;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class GenericTableModel<T> extends AbstractTableModel {

    private final String[] columns;
    private List<T> data;
    private final BiFunction<T, Integer, Object> valueExtractor;

    public GenericTableModel(String[] columns, BiFunction<T, Integer, Object> valueExtractor) {
        this.columns = columns;
        this.data = new ArrayList<>();
        this.valueExtractor = valueExtractor;
    }

    public void setData(List<T> data) {
        this.data = data;
        fireTableDataChanged();
    }
    
    public T getRow(int row) {
        if (row >= 0 && row < data.size()) return data.get(row);
        return null;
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
    public String getColumnName(int column) {
        return columns[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        if (columnIndex == 0 && columns.length > 0 && "ID".equalsIgnoreCase(columns[0])) {
            return rowIndex + 1;
        }
        return valueExtractor.apply(data.get(rowIndex), columnIndex);
    }
    
    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        // Editable only if it's the actions column? 
        // For simplicity let's say last column is actions
        return columnIndex == getColumnCount() - 1; 
    }
}
