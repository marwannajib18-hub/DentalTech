package ma.project.dentalTech.mvc.ui.palette.tables;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableModel;
import java.awt.*;

public class CustomTable extends JTable {

    public CustomTable(TableModel model) {
        super(model);
        setShowVerticalLines(false);
        setRowHeight(40);
        setShowHorizontalLines(true);
        setGridColor(new Color(60, 60, 80));
        setSelectionBackground(new Color(0, 230, 255)); // Cyan
        setSelectionForeground(new Color(20, 20, 20));
        setFont(new Font("Segoe UI", Font.PLAIN, 14));
        setForeground(Color.WHITE);
        setBackground(new Color(20, 30, 50, 200)); // Semi-transparent dark

        getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        getTableHeader().setBackground(new Color(30, 40, 60));
        getTableHeader().setForeground(Color.WHITE);
        getTableHeader().setReorderingAllowed(false);

        setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                if (!isSelected) {
                    c.setBackground(new Color(20, 30, 50, 0)); // Transparent usually, or match table bg
                    // But JTable paints bg first. Cells should be transparent if we want table bg
                    // to show.
                    // If we want alternating rows, we handle it here.
                    // For now, let's keep it simple: matches table bg or transparent.
                    ((JComponent) c).setOpaque(false);
                } else {
                    ((JComponent) c).setOpaque(true);
                }
                c.setForeground(isSelected ? Color.BLACK : Color.WHITE);
                return c;
            }
        });
        setOpaque(false);
        setFillsViewportHeight(true);
    }
}
