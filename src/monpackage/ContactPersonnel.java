package monpackage;

public class ContactPersonnel  extends Contact {
	private String dateAnniversaire;
    private String relation;

    public ContactPersonnel(int id, String nom, String telephone, String email,
                             String adresse, String dateAnniversaire, String relation) {
        super(id, nom, telephone, email, adresse);
        this.dateAnniversaire = dateAnniversaire;
        this.relation = relation;
    }

    public String getDateAnniversaire() { return dateAnniversaire; }
    public void setDateAnniversaire(String d) { this.dateAnniversaire = d; }

    public String getRelation() { return relation; }
    public void setRelation(String r) { this.relation = r; }

    @Override
    public String typeContact() { return "Personnel"; }

    @Override
    public void afficherDetails() {
        System.out.println("---- Contact Personnel ----");
        System.out.println("Nom          : " + getNom());
        System.out.println("Telephone    : " + getTelephone());
        System.out.println("Email        : " + getEmail());
        System.out.println("Adresse      : " + getAdresse());
        System.out.println("Anniversaire : " + dateAnniversaire);
        System.out.println("Relation     : " + relation);
    }

    @Override
    public void envoyerMessage(String contenu) {
        System.out.println("[Message perso a " + getNom() + "] " + contenu);
    }

}
