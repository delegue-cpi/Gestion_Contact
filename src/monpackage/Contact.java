package monpackage;

public abstract class Contact implements Contactable {

    private int id;
    private String nom;
    private String telephone;
    private String email;
    private String adresse;

    public Contact(int id, String nom, String telephone, String email, String adresse) {
        this.id = id;
        this.nom = nom;
        this.telephone = telephone;
        this.email = email;
        this.adresse = adresse;
    }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getTelephone() { return telephone; }
    public void setTelephone(String telephone) { this.telephone = telephone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; 
    }
    public String getAdresse() { return adresse; }
    public void setAdresse(String adresse) { this.adresse = adresse; }

    /** Chaque sous-classe dit quel est son type : Personnel / Professionnel / Autre */
    public abstract String typeContact();

    /** Affichage polymorphe : chaque sous-classe montre ses champs propres */
    public abstract void afficherDetails();

    /** Resume court utilise dans la liste (JList) de l'interface graphique */
    public String resume() {
        return nom + "  -  " + telephone + "  (" + typeContact() + ")";
    }

    @Override
    public void envoyerMessage(String contenu) {
        System.out.println("Message a " + nom + " (" + telephone + ") : " + contenu);
    }

}
