package smartcampus.controller;

import java.time.LocalDate;
import java.util.List;
import smartcampus.dao.LostFoundDAO;
import smartcampus.model.LostFoundItem;
import smartcampus.util.CampusException;
import smartcampus.util.FileExportUtil;
import smartcampus.util.ValidationUtil;

/**
 * Controller for Lost & Found reporting, search, and admin status changes.
 */
public class LostFoundController {
    private final LostFoundDAO lostFoundDAO = new LostFoundDAO();

    public List<LostFoundItem> getAllItems() throws CampusException {
        return lostFoundDAO.findAll();
    }

    public List<LostFoundItem> searchItems(String keyword) throws CampusException {
        if (ValidationUtil.isBlank(keyword)) {
            return lostFoundDAO.findAll();
        }
        return lostFoundDAO.search(keyword);
    }

    public void reportItem(LostFoundItem item, String actorUsername) throws CampusException {
        ValidationUtil.requireNonBlank(item.getItemName(), "Item Name");
        ValidationUtil.requireNonBlank(item.getDescription(), "Description");
        ValidationUtil.requireNonBlank(item.getLocation(), "Location");
        ValidationUtil.requireNonBlank(item.getContactInfo(), "Contact Information");
        if (item.getReportedDate() == null) {
            item.setReportedDate(LocalDate.now());
        }
        lostFoundDAO.create(item);
        FileExportUtil.logActivity(actorUsername, "Reported " + item.getReportType() + " item: " + item.getItemName());
    }

    public void updateItemStatus(int itemId, LostFoundItem.Status status, String actorUsername) throws CampusException {
        lostFoundDAO.updateStatus(itemId, status);
        FileExportUtil.logActivity(actorUsername, "Marked item #" + itemId + " as " + status);
    }

    public void deleteItem(int itemId, String actorUsername) throws CampusException {
        lostFoundDAO.delete(itemId);
        FileExportUtil.logActivity(actorUsername, "Deleted Lost & Found item #" + itemId);
    }
}
