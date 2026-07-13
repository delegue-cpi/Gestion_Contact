package monpackage;

public class ContactAutre extends Contact {
		
	  private String note;

	    public ContactAutre(int id, String nom, String telephone, String email,
	                         String adresse, String note) {
	        super(id, nom, telephone, email, adresse);
	        this.note = note;
	    }

	    public String getNote() { return note; }
	    public void setNote(String note) { this.note = note; }

	    @Override
	    public String typeContact() { return "Autre"; }

	    @Override
	    public void afficherDetails() {
	        System.out.println("---- Autre Contact ----");
	        System.out.println("Nom       : " + getNom());
	        System.out.println("Telephone : " + getTelephone());
	        System.out.println("Email     : " + getEmail());
	        System.out.println("Adresse   : " + getAdresse());
	        System.out.println("Note      : " + note);
	    }
}
