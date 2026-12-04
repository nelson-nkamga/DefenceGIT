package com.enspd.soutenances.notification.domain;
import com.enspd.soutenances.common.domain.BaseEntity;
import com.enspd.soutenances.utilisateur.domain.Utilisateur;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="notification")
public class Notification extends BaseEntity {
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="utilisateur_id",nullable=false) private Utilisateur utilisateur;
 @Column(nullable=false,columnDefinition="text") private String message;
 @Enumerated(EnumType.STRING) @Column(nullable=false,length=30) private TypeNotification type;
 @Column(nullable=false) private boolean lue;
 @Column(name="date_creation",nullable=false) private Instant dateCreation=Instant.now();
 public Notification() {}
}
