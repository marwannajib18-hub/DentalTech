package ma.project.dentalTech.service.statisticsModule.api;

public interface StatisticsService {
    int getPointsTotal(Long cabinetId); // Patients count

    int getUsersTotal(Long cabinetId);

    int getTodayRdvCount(Long cabinetId);

    double getMonthlyRevenue(Long cabinetId);
}
