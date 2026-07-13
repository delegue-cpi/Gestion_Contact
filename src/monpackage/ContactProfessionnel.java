package monpackage;

public class ContactProfessionnel extends Contact {

	    private String societe;
	    private String poste;

	    public ContactProfessionnel(int id, String nom, String telephone, String email,
	                                 String adresse, String societe, String poste) {
	        super(id, nom, telephone, email, adresse);
	        this.societe = societe;
	        this.poste = poste;
	    }

	    public String getSociete() { return societe; }
	    public void setSociete(String s) { this.societe = s; }

	    public String getPoste() { return poste; }
	    public void setPoste(String p) { this.poste = p; }

	    @Override
	    public String typeContact() { return "Professionnel"; }

	    @Override
	    public void afficherDetails() {
	        System.out.println("---- Contact Professionnel ----");
	        System.out.println("Nom       : " + getNom());
	        System.out.println("Telephone : " + getTelephone());
	        System.out.println("Email     : " + getEmail());
	        System.out.println("Adresse   : " + getAdresse());
	        System.out.println("Societe   : " + societe);
	        System.out.println("Poste     : " + poste);
	    }

	    @Override
	    public void envoyerMessage(String contenu) {
	        System.out.println("[Message professionnel a " + getNom() + ", " + societe + "] " + contenu);
	    }
}
