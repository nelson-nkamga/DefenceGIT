package com.enspd.soutenances.utilisateur.domain;

import com.enspd.soutenances.common.domain.BaseEntity;
import jakarta.persistence.*;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "utilisateur")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Utilisateur extends BaseEntity {
    @Column(nullable=false,length=100) private String nom;
    @Column(nullable=false,length=100) private String prenom;
    @Column(nullable=false,unique=true,length=255) private String email;
    @Column(length=30) private String telephone;
    @Column(name="mot_de_passe_hash",nullable=false,length=255) private String motDePasseHash;

    @Enumerated(EnumType.STRING)
    @ElementCollection(fetch=FetchType.EAGER)
    @CollectionTable(name="utilisateur_role",joinColumns=@JoinColumn(name="utilisateur_id"))
    @Column(name="role",nullable=false,length=30)
    private Set<RoleUtilisateur> roles=new HashSet<>();

    @Enumerated(EnumType.STRING)
    @Column(name="statut_compte",nullable=false,length=20)
    private StatutCompte statut=StatutCompte.ACTIF;

    @Column(name="tentative_echec",nullable=false)
    private int tentativeEchec;
    @Column(name="verrouille_jusqua")
    private Instant verrouilleJusqua;

    protected Utilisateur() {}

    public void initialiser(String nom,String prenom,String email,String telephone,String hash,
                            StatutCompte statut,Set<RoleUtilisateur> roles) {
        this.nom=nom; this.prenom=prenom; this.email=email; this.telephone=telephone;
        this.motDePasseHash=hash; this.statut=statut;
        this.roles.clear(); this.roles.addAll(roles);
    }
    public String getNom(){return nom;} public String getPrenom(){return prenom;}
    public String getEmail(){return email;} public String getTelephone(){return telephone;}
    public String getMotDePasseHash(){return motDePasseHash;} public Set<RoleUtilisateur> getRoles(){return Set.copyOf(roles);}
    public StatutCompte getStatut(){return statut;}
    public void modifierProfil(String telephone,String email){this.telephone=telephone;this.email=email;}
    public void changerMotDePasse(String hash){this.motDePasseHash=hash;}
    public void activer(){this.statut=StatutCompte.ACTIF;} public void desactiver(){this.statut=StatutCompte.DESACTIVE;}
    public void mettreStatut(StatutCompte statut){this.statut=statut;}
    public void remplacerRoles(Set<RoleUtilisateur> roles){this.roles.clear();this.roles.addAll(roles);}
    public boolean estVerrouille(){return verrouilleJusqua!=null&&verrouilleJusqua.isAfter(Instant.now());}
    public void enregistrerEchec(){tentativeEchec++;if(tentativeEchec>=5)verrouilleJusqua=Instant.now().plusSeconds(900);}
    public void reinitialiserEchecs(){tentativeEchec=0;verrouilleJusqua=null;}
}
