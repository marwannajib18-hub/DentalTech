package ma.project.dentalTech.configuration;

import java.util.Properties;
import java.util.HashMap;
import java.util.Map;
import java.sql.Connection;
import java.sql.SQLException;

import ma.project.dentalTech.configuration.util.PropertiesExtractor;

// =========================================
// REPOSITORIES
// =========================================
import ma.project.dentalTech.repository.modules.users.api.*;
import ma.project.dentalTech.repository.modules.users.impl.*;
import ma.project.dentalTech.repository.modules.patient.api.PatientRepository;
import ma.project.dentalTech.repository.modules.patient.impl.PatientRepositoryImpl;

// =========================================
// SERVICES
// =========================================
// Auth
import ma.project.dentalTech.service.modules.auth.api.AuthService;
import ma.project.dentalTech.service.modules.auth.impl.AuthServiceImpl;
import ma.project.dentalTech.service.authentificationService.api.AuthorizationService;
import ma.project.dentalTech.service.authentificationService.impl.AuthorizationServiceImpl;
// Profile
// Profile
import ma.project.dentalTech.service.profileService.api.ProfileService;
import ma.project.dentalTech.service.profileService.impl.ProfileServiceImpl;
// Stats
import ma.project.dentalTech.service.statisticsModule.api.StatisticsService;
import ma.project.dentalTech.service.statisticsModule.impl.StatisticsServiceImpl;

// Patient
import ma.project.dentalTech.service.modules.patient.api.PatientService;
import ma.project.dentalTech.service.modules.patient.baseImplementation.PatientServiceImpl;

// Agenda
import ma.project.dentalTech.repository.modules.agenda.api.RdvRepository;
import ma.project.dentalTech.repository.modules.agenda.impl.RdvRepositoryImpl;

// Cabinet
import ma.project.dentalTech.repository.modules.cabinet.api.CabinetMedicalRepository;
import ma.project.dentalTech.repository.modules.cabinet.impl.CabinetMedicalRepositoryImpl;
import ma.project.dentalTech.repository.modules.cabinet.api.ChargesRepository;
import ma.project.dentalTech.repository.modules.cabinet.impl.ChargesRepositoryImpl;
import ma.project.dentalTech.repository.modules.cabinet.api.RevenuesRepository;
import ma.project.dentalTech.repository.modules.cabinet.impl.RevenuesRepositoryImpl;

// Dossier
import ma.project.dentalTech.repository.modules.dossierMedical.api.DossierMedicalRepository;
import ma.project.dentalTech.repository.modules.dossierMedical.impl.DossierMedicalRepositoryImpl;
import ma.project.dentalTech.repository.modules.dossierMedical.api.ConsultationRepository;
import ma.project.dentalTech.repository.modules.dossierMedical.impl.ConsultationRepositoryImpl;
import ma.project.dentalTech.repository.modules.dossierMedical.api.ActeRepository;
import ma.project.dentalTech.repository.modules.dossierMedical.impl.ActeRepositoryImpl;

// =========================================
// CONTROLLERS
// =========================================
// Bridge
import ma.project.dentalTech.mvc.bridge.AuthServiceAdapter;

// Auth Module
import ma.project.dentalTech.mvc.controllers.authentificationModule.api.LoginController;
import ma.project.dentalTech.mvc.controllers.authentificationModule.impl.LoginControllerImpl;

// Dashboard Module
import ma.project.dentalTech.mvc.controllers.dashboardModule.api.DashboardController;
import ma.project.dentalTech.mvc.controllers.dashboardModule.impl.DashboardControllerImpl;

// Profile Module
import ma.project.dentalTech.mvc.controllers.profileModule.api.ProfileController;
import ma.project.dentalTech.mvc.controllers.profileModule.impl.ProfileControllerImpl;

// Other Modules
import ma.project.dentalTech.mvc.controllers.otherModules.api.PatientsController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.PatientsControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.CaisseController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.CaisseControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.UsersController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.UsersControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.CabinetsController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.CabinetsControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.DossiersController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.DossiersControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.ParametrageController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.ParametrageControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.ConsultationController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.ConsultationControllerImpl;

import ma.project.dentalTech.mvc.controllers.otherModules.api.AgendaController;
import ma.project.dentalTech.mvc.controllers.otherModules.impl.AgendaControllerImpl;

public class ApplicationContext {

    private static ApplicationContext instance;
    private Properties properties;
    private static final String APP_PROPS = "config/application.properties";

    // Repositories exposed
    private RoleRepository roleRepository;
    private AdminRepository adminRepository;
    private MedecinRepository medecinRepository;
    private SecretaireRepository secretaireRepository;
    private StaffRepository staffRepository;
    private UtilisateurRepository<ma.project.dentalTech.entities.users.Utilisateur> utilisateurRepository;
    private PatientRepository patientRepository;
    private RdvRepository rdvRepository;
    private CabinetMedicalRepository cabinetMedicalRepository;
    private ChargesRepository chargesRepository;
    private RevenuesRepository revenuesRepository;
    private DossierMedicalRepository dossierMedicalRepository;
    private ConsultationRepository consultationRepository;
    private ActeRepository acteRepository;

    // Services exposed
    private AuthServiceAdapter authServiceAdapter;
    private ProfileService profileService;
    private PatientService patientService;
    private StatisticsService statisticsService;

    // Controllers exposed
    private DashboardController dashboardController;
    private LoginController loginController;

    private PatientsController patientsController;
    private CaisseController caisseController;
    private UsersController usersController;
    private CabinetsController cabinetsController;
    private DossiersController dossiersController;
    private ParametrageController parametrageController;
    private ProfileController profileController;
    private ConsultationController consultationController;
    private AgendaController agendaController;

    private ApplicationContext() {
        // 1. Load Properties
        try {
            this.properties = PropertiesExtractor.loadConfigFile(APP_PROPS);
        } catch (Exception e) {
            System.err.println("Warning: Could not load " + APP_PROPS + " - using empty defaults.");
            this.properties = new Properties();
        }

        // 2. Initialize Components
        initializeComponents();
    }

    private void initializeComponents() {
        try {
            // A. Infrastructure
            Connection connection = SessionFactory.getInstance().getConnection();

            // B. Repositories
            this.roleRepository = new RoleRepositoryImpl(connection);

            this.adminRepository = new AdminRepositoryImpl(connection);
            this.medecinRepository = new MedecinRepositoryImpl(connection);
            this.secretaireRepository = new SecretaireRepositoryImpl(connection);
            this.staffRepository = new StaffRepositoryImpl(connection);

            this.patientRepository = new PatientRepositoryImpl(connection);
            this.rdvRepository = new ma.project.dentalTech.repository.modules.agenda.impl.RdvRepositoryImpl(connection);

            this.cabinetMedicalRepository = new ma.project.dentalTech.repository.modules.cabinet.impl.CabinetMedicalRepositoryImpl(
                    connection);
            this.chargesRepository = new ma.project.dentalTech.repository.modules.cabinet.impl.ChargesRepositoryImpl(
                    connection);
            this.revenuesRepository = new ma.project.dentalTech.repository.modules.cabinet.impl.RevenuesRepositoryImpl(
                    connection);
            this.dossierMedicalRepository = new DossierMedicalRepositoryImpl(connection);
            this.consultationRepository = new ConsultationRepositoryImpl(connection);
            this.acteRepository = new ActeRepositoryImpl(connection);

            // Composite Repo for generic User handling
            this.utilisateurRepository = new CompositeUtilisateurRepository(
                    adminRepository, medecinRepository, secretaireRepository, staffRepository);

            // C. Service Layer
            AuthorizationService authorizationService = new ma.project.dentalTech.service.authentificationService.impl.AuthorizationServiceImpl();
            AuthService authService = new AuthServiceImpl(utilisateurRepository);

            this.profileService = new ProfileServiceImpl(utilisateurRepository, roleRepository, authService);
            this.patientService = new PatientServiceImpl(patientRepository);
            this.statisticsService = new StatisticsServiceImpl(patientRepository, utilisateurRepository, rdvRepository,
                    revenuesRepository);

            // D. Controller Layer

            // Bridge
            this.authServiceAdapter = new AuthServiceAdapter(authService, authorizationService);

            // Core Controllers
            this.loginController = new LoginControllerImpl(this.authServiceAdapter);
            this.dashboardController = new DashboardControllerImpl(authorizationService, this.loginController);
            this.profileController = new ProfileControllerImpl(this.profileService);

            // Module Controllers
            this.patientsController = new PatientsControllerImpl(patientRepository);
            this.caisseController = new CaisseControllerImpl(chargesRepository, revenuesRepository);
            this.usersController = new UsersControllerImpl();
            this.cabinetsController = new CabinetsControllerImpl(cabinetMedicalRepository);
            this.dossiersController = new DossiersControllerImpl(dossierMedicalRepository);
            this.parametrageController = new ParametrageControllerImpl();
            this.consultationController = new ConsultationControllerImpl(consultationRepository);
            this.agendaController = new AgendaControllerImpl(rdvRepository);

        } catch (SQLException e) {
            System.err.println("FATAL: Could not initialize ApplicationContext due to Database Error");
            e.printStackTrace();
            throw new RuntimeException("Database connection failed during startup", e);
        }
    }

    public static synchronized ApplicationContext getInstance() {
        if (instance == null) {
            instance = new ApplicationContext();
        }
        return instance;
    }

    public String getProperty(String key) {
        return properties.getProperty(key);
    }

    public String getProperty(String key, String defaultValue) {
        return properties.getProperty(key, defaultValue);
    }

    // =========================================
    // Component Accessors
    // =========================================

    public AuthServiceAdapter authServiceAdapter() {
        return this.authServiceAdapter;
    }

    public ProfileService profileService() {
        return this.profileService;
    }

    public PatientService patientService() {
        return this.patientService;
    }

    public StatisticsService statisticsService() {
        return this.statisticsService;
    }

    public PatientRepository patientRepository() {
        return this.patientRepository;
    }

    public RdvRepository rdvRepository() {
        return this.rdvRepository;
    }

    public RoleRepository roleRepository() {
        return this.roleRepository;
    }

    public AdminRepository adminRepository() {
        return this.adminRepository;
    }

    public MedecinRepository medecinRepository() {
        return this.medecinRepository;
    }

    public SecretaireRepository secretaireRepository() {
        return this.secretaireRepository;
    }

    public StaffRepository staffRepository() {
        return this.staffRepository;
    }

    public UtilisateurRepository<ma.project.dentalTech.entities.users.Utilisateur> utilisateurRepository() {
        return this.utilisateurRepository;
    }

    public CabinetMedicalRepository cabinetMedicalRepository() {
        return this.cabinetMedicalRepository;
    }

    public ChargesRepository chargesRepository() {
        return this.chargesRepository;
    }

    public RevenuesRepository revenuesRepository() {
        return this.revenuesRepository;
    }

    public DossierMedicalRepository dossierMedicalRepository() {
        return this.dossierMedicalRepository;
    }

    public ConsultationRepository consultationRepository() {
        return this.consultationRepository;
    }

    public ActeRepository acteRepository() {
        return this.acteRepository;
    }

    public DashboardController dashboardController() {
        return this.dashboardController;
    }

    public LoginController loginController() {
        return this.loginController;
    }

    public ProfileController profileController() {
        return this.profileController;
    }

    public PatientsController patientsController() {
        return this.patientsController;
    }

    public CaisseController caisseController() {
        return this.caisseController;
    }

    public UsersController usersController() {
        return this.usersController;
    }

    public CabinetsController cabinetsController() {
        return this.cabinetsController;
    }

    public DossiersController dossiersController() {
        return this.dossiersController;
    }

    public ParametrageController parametrageController() {
        return this.parametrageController;
    }

    public ConsultationController consultationController() {
        return this.consultationController;
    }

    public AgendaController agendaController() {
        return this.agendaController;
    }

}
