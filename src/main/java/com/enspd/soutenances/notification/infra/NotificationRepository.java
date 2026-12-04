package com.enspd.soutenances.notification.infra;
import com.enspd.soutenances.notification.domain.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface NotificationRepository extends JpaRepository<Notification,Long> { List<Notification> findByUtilisateurIdAndLueFalse(Long utilisateurId); }
