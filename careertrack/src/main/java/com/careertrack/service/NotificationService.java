package com.careertrack.service;

import com.careertrack.entity.Announcement;
import com.careertrack.entity.Notification;
import com.careertrack.entity.User;
import com.careertrack.repository.AnnouncementRepository;
import com.careertrack.repository.NotificationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class NotificationService {

    @Autowired
    private NotificationRepository notificationRepository;

    @Autowired
    private AnnouncementRepository announcementRepository;

    public List<Notification> getNotificationsForUser(User user) {
        return notificationRepository.findByUserOrUserIsNullOrderByCreatedAtDesc(user);
    }

    public long getUnreadCount(User user) {
        return notificationRepository.countByUserAndIsReadFalse(user);
    }

    public Notification createNotification(User user, String title, String message, String type, String url) {
        Notification n = new Notification(user, title, message, type, url);
        return notificationRepository.save(n);
    }

    public void markAsRead(User user, Long id) {
        Optional<Notification> opt = notificationRepository.findById(id);
        if (opt.isPresent()) {
            Notification n = opt.get();
            if (n.getUser() != null && n.getUser().getId().equals(user.getId())) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        }
    }

    public void markAllAsRead(User user) {
        List<Notification> list = notificationRepository.findByUserOrUserIsNullOrderByCreatedAtDesc(user);
        for (Notification n : list) {
            if (n.getUser() != null && n.getUser().getId().equals(user.getId()) && !n.isRead()) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        }
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByPostedAtDesc();
    }

    public List<Announcement> getRecentAnnouncements() {
        return announcementRepository.findTop5ByOrderByPostedAtDesc();
    }

    public Announcement createAnnouncement(Announcement a) {
        return announcementRepository.save(a);
    }

    public void deleteAnnouncement(Long id) {
        announcementRepository.deleteById(id);
    }
}