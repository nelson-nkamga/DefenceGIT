package com.enspd.soutenances.utilisateur.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;

@Entity
@Table(name = "etudiant")
@PrimaryKeyJoinColumn(name = "utilisateur_id")
public class Etudiant extends Utilisateur {
    @Column(nullable = false, unique = true, length = 50)
    private String matricule;
    @Column(nullable = false, length = 100)
    private String filiere;
    @Column(nullable = false, length = 50)
    private String niveau;

    public Etudiant() {}
    public void initialiserEtudiant(String matricule, String filiere, String niveau) {
        this.matricule = matricule;
        this.filiere = filiere;
        this.niveau = niveau;
    }
    public String getMatricule() { return matricule; }
    public String getFiliere() { return filiere; }
    public String getNiveau() { return niveau; }
}
