package ma.project.dentalTech.mvc.ui.frames;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

import lombok.Getter;
import lombok.Setter;
import ma.project.dentalTech.configuration.ApplicationContext;
import ma.project.dentalTech.entities.agenda.RDV;
import ma.project.dentalTech.entities.cabinet.Revenues;
import ma.project.dentalTech.entities.patient.Patient;
import ma.project.dentalTech.mvc.controllers.dashboardModule.api.DashboardController;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.dto.profileDtos.ProfileData;
import ma.project.dentalTech.mvc.ui.pages.pagesNames.ApplicationPages;
import ma.project.dentalTech.mvc.ui.palette.menu.MyMenuBar;
import ma.project.dentalTech.mvc.ui.pages.commonPages.CenterPanel;
import ma.project.dentalTech.mvc.ui.pages.commonPages.FooterPanel;
import ma.project.dentalTech.mvc.ui.pages.commonPages.HeaderBannerPanel;
import ma.project.dentalTech.mvc.ui.palette.utils.HeaderWindowControls;
import ma.project.dentalTech.mvc.ui.palette.notification.NotificationLevel;
import ma.project.dentalTech.mvc.ui.palette.sidebarBuilder.NavigationSpecs;
import ma.project.dentalTech.mvc.ui.palette.sidebarBuilder.SidebarBuilder;
import ma.project.dentalTech.mvc.ui.palette.utils.ImageTools;
import ma.project.dentalTech.service.authentificationService.api.AuthorizationService;
import ma.project.dentalTech.service.profileService.api.ProfileService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class DashboardUI extends JFrame {

    private final DashboardController controller;
    private final AuthorizationService authorizationService;

    private UserPrincipal principal;

    // UI parts
    private HeaderBannerPanel headerBanner;
    private FooterPanel footer;
    private CenterPanel center;

    // Drag window
    private Point dragOffset;

    public DashboardUI(DashboardController controller,
            AuthorizationService authorizationService,
            UserPrincipal principal) {

        this.controller = controller;
        this.authorizationService = authorizationService;
        this.principal = principal;

        setSize(1620, 1020);
        setLocationRelativeTo(null);
        setResizable(true);

        // ✅ comme LoginUI
        setUndecorated(true);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);

        setJMenuBar(buildMenuBar());
        setContentPane(buildRoot());

        // default
        navigateTo(ApplicationPages.DASHBOARD);

        refreshNotificationBadge();

        setVisible(true);
    }

    // API Controller -> View ———————————————————————————————————————————————
    public void refreshSession(UserPrincipal principal) {
        this.principal = principal;
        if (headerBanner != null)
            headerBanner.refresh(principal);
        // if (sideBar != null) sideBar.refresh(principal); // si tu as cette méthode
        // (sinon supprime la ligne)
    }

    public void refreshHeaderFromProfile(ProfileData p) {
        if (p == null)
            return;

        // 1) Mettre à jour principal (session) si tu veux refléter partout
        // (selon ton design, tu peux aussi juste rafraîchir le header)
        if (principal != null) {
            // On garde l'id/login/roles/privileges existants, on remplace juste
            // nom/email/avatar si souhaité
            // ⚠️ Ici, UserPrincipal est un record ? sinon adapte.
            principal = new UserPrincipal(
                    principal.id(),
                    (safe(p.prenom()) + " " + safe(p.nom())).trim(),
                    p.email(),
                    principal.login(),
                    principal.rolePrincipal(),
                    principal.roles(),
                    principal.privileges(),
                    principal.cabinetId());
        }

        // 2) Rafraîchir le header
        if (headerBanner != null) {
            headerBanner.refresh(principal);

            // avatar : si ton HeaderBannerPanel supporte un setter d’avatar, appelle-le ici
            // headerBanner.setAvatarPath(p.avatar());
            try {
                // p.avatar() = "avatars/u1_xxx.png" (relatif)
                ImageIcon icon = ImageTools.loadAvatarFromProfilePath(p.avatar(), 40, 40);
                headerBanner.setAvatarIcon(icon);
            } catch (Exception ignored) {
            }

        }
    }

    // petit helper local
    private String safe(String s) {
        return s == null ? "" : s;
    }

    public void navigateTo(ApplicationPages page) {
        openPage(page);
    }

    public void showNotificationsCount(int count) {
        if (headerBanner != null)
            headerBanner.setNotificationCount(count);
    }

    public void showNotificationsCount(int count, NotificationLevel level) {
        if (headerBanner != null)
            headerBanner.setNotificationCount(count, level);
    }

    public void refreshNotificationBadge() {
        showNotificationsCount(calculateNotificationsCount(), NotificationLevel.INFO);
    }

    private int calculateNotificationsCount() {
        int count = 0;
        try {
            ApplicationContext context = ApplicationContext.getInstance();
            LocalDate today = LocalDate.now();
            LocalDateTime now = LocalDateTime.now();
            Long cabinetId = principal != null ? principal.cabinetId() : null;

            boolean isMedecin = principal != null && principal.roles() != null
                    && principal.roles().contains(ma.project.dentalTech.entities.enums.RoleType.MEDECIN);

            var rdvRepo = context.rdvRepository();
            var patientRepo = context.patientRepository();
            var revenuesRepo = context.revenuesRepository();

            if (rdvRepo != null && patientRepo != null) {
                List<RDV> todaysRdvs = rdvRepo.findTodayRdv(cabinetId);
                for (RDV rdv : todaysRdvs) {
                    if (rdv.getDateHeure() == null)
                        continue;
                    if (rdv.getDateHeure().isBefore(now.minusHours(1)))
                        continue;
                    if (isMedecin && principal != null
                            && !java.util.Objects.equals(rdv.getMedecinId(), principal.id())) {
                        continue;
                    }
                    count++;
                }
            }

            if (patientRepo != null) {
                List<Patient> patients = patientRepo.findAllByCabinetId(cabinetId);
                for (Patient patient : patients) {
                    if (patient.getDateCreation() != null && patient.getDateCreation().toLocalDate().isEqual(today)) {
                        count++;
                    }
                }
            }

            if (revenuesRepo != null && !isMedecin) {
                List<Revenues> revenues = revenuesRepo.findAllByCabinetId(cabinetId);
                for (Revenues revenue : revenues) {
                    if (revenue.getDate() != null && revenue.getDate().toLocalDate().isEqual(today)) {
                        count++;
                    }
                }
            }

            if (principal != null) {
                count++;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return count;
    }

    /**
     * Navigation : le SideBar appelle cette méthode.
     * - Le controller construit/retourne le panel de la page demandée
     * - Le panel est injecté dans le CenterPanel (CardLayout)
     *
     * Côté controller, adapte la signature pour retourner un JComponent :
     * JComponent onNavigateRequested(DashboardPage page);
     */
    private void openPage(ApplicationPages page) {
        if (page == null || center == null)
            return;

        JComponent view = controller.onNavigateRequested(page);
        if (view != null)
            center.upsertPage(page, view);
        center.showPage(page);
        refreshNotificationBadge();
    }

    // UI Builders ———————————————————————————————————————————————————————
    private JMenuBar buildMenuBar() {
        return new MyMenuBar(
                e -> controller.onLogoutRequested(),
                e -> controller.onExitRequested());
    }

    private JComponent buildTopBar() {
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);

        headerBanner = new HeaderBannerPanel(principal, this::openPage);

        // charger et afficher l’avatar déjà en BD dès le démarrage
        try {
            var profileService = ApplicationContext.getInstance().profileService();
            // Use username to load profile to avoid ID collision issues
            var profile = profileService.loadByUsername(principal.login());
            headerBanner.refreshFromProfile(profile);
        } catch (Exception ignored) {
            /* on garde l’avatar default si erreur */}

        // ✅ on passe headerBanner
        JComponent controls = new HeaderWindowControls(this, headerBanner);

        installWindowDrag(headerBanner);
        installWindowDrag(top);

        top.add(headerBanner, BorderLayout.CENTER);
        top.add(controls, BorderLayout.EAST);
        return top;
    }

    // la fenêtre sans décoration, a perdu l'option de la glisser dans l'écran là où
    // on veut
    // avec installWindowDrag avec un component en paramètre, on peut ajouter un
    // mouvement (Motion) de glissement à partir de ce componenet
    private void installWindowDrag(Component c) {
        c.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                dragOffset = e.getPoint();
            }
        });
        c.addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragOffset == null)
                    return;
                Point p = e.getLocationOnScreen();
                setLocation(p.x - dragOffset.x, p.y - dragOffset.y);
            }
        });
    }

    private JComponent buildSideBar() {

        var items = NavigationSpecs.forPrincipal(principal);

        return SidebarBuilder.build(
                this, // parentForAlerts
                principal,
                authorizationService,
                items,
                (source, pageId) -> {
                    ApplicationPages page = ApplicationPages.valueOf(pageId);
                    if (page == ApplicationPages.LOGOUT) {
                        controller.onLogoutRequested();
                    } else {
                        openPage(page);
                    }
                },
                true // hideForbidden : true = cacher, false = désactiver
        );
    }

    private JComponent buildCenter() {
        center = new CenterPanel();
        return center;
    }

    private JComponent buildFooter() {
        footer = new FooterPanel();
        return footer;
    }

    private JPanel buildRoot() {
        // Use BackgroundPanel for the main container
        ma.project.dentalTech.mvc.ui.palette.utils.BackgroundPanel root = new ma.project.dentalTech.mvc.ui.palette.utils.BackgroundPanel(
                "/images/background_theme.jpg");
        root.setLayout(new BorderLayout(10, 10)); // Added gap
        root.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        north.add(buildTopBar());

        root.add(north, BorderLayout.NORTH);

        // Wrap Sidebar to ensure transparency if possible or add a glass effect
        JComponent sidebar = buildSideBar();
        if (sidebar instanceof JPanel)
            ((JPanel) sidebar).setOpaque(false); // Try to force transparency
        root.add(sidebar, BorderLayout.WEST);

        // Wrap Center
        JComponent centerComp = buildCenter();
        if (centerComp instanceof JPanel)
            ((JPanel) centerComp).setOpaque(false);
        root.add(centerComp, BorderLayout.CENTER);

        JComponent footerComp = buildFooter();
        if (footerComp instanceof JPanel)
            ((JPanel) footerComp).setOpaque(false);
        root.add(footerComp, BorderLayout.SOUTH);

        return root;
    }

}
