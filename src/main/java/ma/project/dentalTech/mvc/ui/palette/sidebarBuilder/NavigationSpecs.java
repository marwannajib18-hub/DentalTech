package ma.project.dentalTech.mvc.ui.palette.sidebarBuilder;

import ma.project.dentalTech.entities.enums.RoleType;
import ma.project.dentalTech.mvc.dto.authentificationDtos.UserPrincipal;
import ma.project.dentalTech.mvc.ui.pages.pagesNames.ApplicationPages;

import java.util.ArrayList;
import java.util.List;

import static ma.project.dentalTech.security.Privileges.*;

public final class NavigationSpecs {

        private NavigationSpecs() {
        }

        public static List<NavSpec> forPrincipal(UserPrincipal principal) {

                boolean isAdmin = principal != null && principal.roles() != null
                                && principal.roles().contains(RoleType.ADMIN);
                boolean isMedecin = principal != null && principal.roles() != null
                                && principal.roles().contains(RoleType.MEDECIN);

                List<NavSpec> items = new ArrayList<>();

                // -------- Général (commun)
                items.add(item("Général", "Dashboard", "/static/icons/menu/dashboard.png", ApplicationPages.DASHBOARD,
                                null));
                items.add(item("Général", "Profil", "/static/icons/profile.png", ApplicationPages.PROFILE, null));
                items.add(item("Général", "Notifications", "/static/icons/bell.png", ApplicationPages.NOTIFICATIONS,
                                null));

                // -------- Admin
                if (isAdmin) {
                        items.add(item("Gestion", "Agenda", "/static/icons/menu/rdvs.png", ApplicationPages.AGENDA,
                                        AGENDA_ACCESS));
                        items.add(item("Gestion", "Patients", "/static/icons/menu/patients.png",
                                        ApplicationPages.PATIENTS,
                                        PATIENT_ACCESS));
                        items.add(item("Gestion", "Caisse", "/static/icons/menu/money.png", ApplicationPages.CAISSE,
                                        CAISSE_ACCESS));
                        items.add(item("Gestion", "Dossiers Médicaux", "/static/icons/menu/dossier.png",
                                        ApplicationPages.DOSSIERS_MEDICAUX,
                                        DOSSIER_ACCESS));

                        items.add(item("Administration", "Cabinets", "/static/icons/cabinet.png",
                                        ApplicationPages.CABINETS,
                                        CABINET_ACCESS));
                        items.add(item("Administration", "Utilisateurs", "/static/icons/menu/staff.png",
                                        ApplicationPages.USERS,
                                        USERS_ACCESS));
                }

                // -------- Médecin
                if (isMedecin) {
                        items.add(item("Cabinet", "Agenda", "/static/icons/menu/rdvs.png", ApplicationPages.AGENDA,
                                        AGENDA_ACCESS));
                        items.add(item("Cabinet", "Patients", "/static/icons/menu/patients.png",
                                        ApplicationPages.PATIENTS,
                                        PATIENT_ACCESS));
                        items.add(item("Cabinet", "Dossiers Médicaux", "/static/icons/menu/dossier.png",
                                        ApplicationPages.DOSSIERS_MEDICAUX,
                                        DOSSIER_ACCESS));
                        // Removed Caisse and Cabinet for Doctors as requested
                        /*
                         * items.add(item("Cabinet", "Caisse", "/static/icons/menu/money.png",
                         * ApplicationPages.CAISSE,
                         * CAISSE_ACCESS));
                         * items.add(item("Cabinet", "Cabinet", "/static/icons/cabinet.png",
                         * ApplicationPages.CABINET,
                         * null));
                         */
                }

                // -------- Secrétaire
                boolean isSecretaire = principal != null && principal.roles() != null
                                && principal.roles().contains(RoleType.SECRETAIRE);

                if (isSecretaire) {
                        items.add(item("Gestion", "Agenda", "/static/icons/menu/rdvs.png", ApplicationPages.AGENDA,
                                        AGENDA_ACCESS));
                        items.add(item("Gestion", "Patients", "/static/icons/menu/patients.png",
                                        ApplicationPages.PATIENTS,
                                        PATIENT_ACCESS));
                        items.add(item("Gestion", "Caisse", "/static/icons/menu/money.png", ApplicationPages.CAISSE,
                                        CAISSE_ACCESS));
                }

                // -------- Staff (Added)
                boolean isStaff = principal != null && principal.roles() != null
                                && principal.roles().contains(RoleType.STAFF);

                if (isStaff) {
                        items.add(item("Gestion", "Agenda", "/static/icons/menu/rdvs.png", ApplicationPages.AGENDA,
                                        AGENDA_ACCESS));
                        items.add(item("Gestion", "Patients", "/static/icons/menu/patients.png",
                                        ApplicationPages.PATIENTS,
                                        PATIENT_ACCESS));
                        // Assuming Staff might strictly be technical or cleaning, but often they need
                        // basic access.
                        // If Staff = Cleaning/Technical, maybe they don't need this.
                        // But user asked "WHAT ROOLS HAVE STAFF NEED TO BE SHOWED".
                        // Let's give them basic access similar to Secretaire for now.
                }

                // Option: secrétaire = sinon, tu peux ajouter un bloc else/if role SECRETAIRE

                // -------- Déconnexion
                items.add(item("Système", "Se déconnecter", "/static/icons/menu/logout.png",
                                ApplicationPages.LOGOUT,
                                null));

                return items;
        }

        private static NavSpec item(String section, String label, String iconPath,
                        ApplicationPages page, String privilegeOrNull) {
                return new NavSpec(section, label, iconPath, page.name(), privilegeOrNull);
        }
}
