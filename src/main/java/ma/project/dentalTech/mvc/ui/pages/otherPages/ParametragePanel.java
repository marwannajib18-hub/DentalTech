package ma.project.dentalTech.mvc.ui.pages.otherPages;

import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import javax.swing.*;
import java.awt.*;

public class ParametragePanel extends JPanel {

    public ParametragePanel(UserPrincipal principal) {
        setLayout(new BorderLayout());
        setOpaque(false);

        // Reuse the Cabinet Panel logic as "Paramètres"
        // In the future this can include Tabs for "General", "Database", "Themes", etc.
        // For now, it maps principally to "Informations Cabinet".

        CabinetsPanel cabinetSettings = new CabinetsPanel(principal,
                ApplicationContext.getInstance().cabinetsController());
        add(cabinetSettings, BorderLayout.CENTER);
    }
}
