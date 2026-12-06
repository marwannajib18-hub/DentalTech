package ma.project.dentalTech.mvc.ui.pages.commonPages;

import java.awt.*;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.*;
import ma.project.dentalTech.mvc.ui.pages.pagesNames.ApplicationPages;

public class CenterPanel extends JPanel {

    private final CardLayout cardLayout = new CardLayout();
    private final Map<ApplicationPages, JComponent> pages = new EnumMap<>(ApplicationPages.class);

    public CenterPanel() {
        setLayout(cardLayout);
        setOpaque(false);
    }

    public void registerPage(ApplicationPages page, JComponent view) {
        upsertPage(page, view);
    }

    /**
     * Ajoute ou remplace la vue d'une page (utile quand le controller retourne un
     * nouveau panel).
     */
    public void upsertPage(ApplicationPages page, JComponent view) {
        if (page == null || view == null)
            return;

        JComponent old = pages.put(page, view);
        if (old != null)
            remove(old);

        if (view instanceof JPanel) {
            ((JPanel) view).setOpaque(false);
            view.setBackground(new Color(0, 0, 0, 0));
        }

        add(view, page.name());
        revalidate();
        repaint();
    }

    public void showPage(ApplicationPages page) {
        if (!pages.containsKey(page))
            return;
        cardLayout.show(this, page.name());
    }
}
