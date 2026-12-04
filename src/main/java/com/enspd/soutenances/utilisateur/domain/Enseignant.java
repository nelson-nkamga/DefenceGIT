package com.enspd.soutenances.utilisateur.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "enseignant")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Enseignant extends Utilisateur {
    @Column(length = 100)
    private String grade;
    @Column(length = 150)
    private String specialite;

    public Enseignant() {}
    public void initialiserEnseignant(String grade, String specialite) {
        this.grade = grade;
        this.specialite = specialite;
    }
    public String getGrade() { return grade; }
    public String getSpecialite() { return specialite; }
}
