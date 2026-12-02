package smartcampus.controller;

import java.time.LocalDate;
import java.util.List;
import smartcampus.dao.EmergencyAlertDAO;
import smartcampus.model.EmergencyAlert;
import smartcampus.util.CampusException;
import smartcampus.util.FileExportUtil;
import smartcampus.util.ValidationUtil;

/**
 * Controller for campus Emergency Alerts.
 */
public class EmergencyAlertController {
    private final EmergencyAlertDAO alertDAO = new EmergencyAlertDAO();

    public List<EmergencyAlert> getAllAlerts() throws CampusException {
        return alertDAO.findAll();
    }

    public List<EmergencyAlert> searchAlerts(String keyword) throws CampusException {
        if (ValidationUtil.isBlank(keyword)) {
            return alertDAO.findAll();
        }
        return alertDAO.search(keyword);
    }

    public void createAlert(EmergencyAlert alert, String actorUsername) throws CampusException {
        ValidationUtil.requireNonBlank(alert.getTitle(), "Alert Title");
        ValidationUtil.requireNonBlank(alert.getDescription(), "Alert Description");
        if (alert.getAlertDate() == null) {
            alert.setAlertDate(LocalDate.now());
        }
        alertDAO.create(alert);
        FileExportUtil.logActivity(actorUsername, "Published " + alert.getPriority() + " alert: " + alert.getTitle());
    }

    public void deleteAlert(int alertId, String actorUsername) throws CampusException {
        alertDAO.delete(alertId);
        FileExportUtil.logActivity(actorUsername, "Deleted alert #" + alertId);
    }
}
