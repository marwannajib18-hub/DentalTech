package ma.project.dentalTech.mvc.ui.pages.dashboardPages.pageFactory;

import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.entities.enums.RoleType;

import javax.swing.*;
import ma.project.dentalTech.mvc.ui.pages.dashboardPages.AdminDashboardPanel;
import ma.project.dentalTech.mvc.ui.pages.dashboardPages.DefaultDashboardPanel;
import ma.project.dentalTech.mvc.ui.pages.dashboardPages.DoctorDashboardPanel;
import ma.project.dentalTech.mvc.ui.pages.dashboardPages.SecretaryDashboardPanel;

public final class DashboardPanelFactory {

    private DashboardPanelFactory() {
    }

    public static JComponent create(UserPrincipal principal) {
        RoleType role = (principal != null) ? principal.rolePrincipal() : null;

        if (role == null) {
            return new DefaultDashboardPanel(principal);
        }

        return switch (role) {
            case ADMIN -> new AdminDashboardPanel(principal);
            case MEDECIN -> new DoctorDashboardPanel(principal);
            case SECRETAIRE -> new SecretaryDashboardPanel(principal);
            case STAFF -> new SecretaryDashboardPanel(principal); // Reuse Secretary view for Staff
            default -> new DefaultDashboardPanel(principal);
        };
    }
}
