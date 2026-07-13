package monpackage;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ContactDAO {
	 public Contact ajouter(Contact c) throws SQLException {
	        String sql = "INSERT INTO contacts (type_contact, nom, telephone, email, adresse, "
	                + "date_anniversaire, relation, societe, poste, note) VALUES (?,?,?,?,?,?,?,?,?,?)";

	        try (Connection conn = ConnexionBD.getConnexion();
	             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

	            ps.setString(1, c.typeContact());
	            ps.setString(2, c.getNom());
	            ps.setString(3, c.getTelephone());
	            ps.setString(4, c.getEmail());
	            ps.setString(5, c.getAdresse());

	            if (c instanceof ContactPersonnel cp) {
	                ps.setString(6, cp.getDateAnniversaire());
	                ps.setString(7, cp.getRelation());
	                ps.setNull(8, Types.VARCHAR);
	                ps.setNull(9, Types.VARCHAR);
	                ps.setNull(10, Types.VARCHAR);
	            } else if (c instanceof ContactProfessionnel cpro) {
	                ps.setNull(6, Types.VARCHAR);
	                ps.setNull(7, Types.VARCHAR);
	                ps.setString(8, cpro.getSociete());
	                ps.setString(9, cpro.getPoste());
	                ps.setNull(10, Types.VARCHAR);
	            } else if (c instanceof ContactAutre ca) {
	                ps.setNull(6, Types.VARCHAR);
	                ps.setNull(7, Types.VARCHAR);
	                ps.setNull(8, Types.VARCHAR);
	                ps.setNull(9, Types.VARCHAR);
	                ps.setString(10, ca.getNote());
	            }
	            ps.executeUpdate();

	            try (ResultSet rs = ps.getGeneratedKeys()) {
	                if (rs.next()) {
	                    c.setId(rs.getInt(1));
	                }
	            }
	        }
	        return c;
	    }

	    /**
	     * Met a jour un contact existant (identifie par son id).
	     */
	    public void modifier(Contact c) throws SQLException {
	        String sql = "UPDATE contacts SET nom=?, telephone=?, email=?, adresse=?, "
	                + "date_anniversaire=?, relation=?, societe=?, poste=?, note=? WHERE id=?";

	        try (Connection conn = ConnexionBD.getConnexion();
	             PreparedStatement ps = conn.prepareStatement(sql)) {

	                 ps.setString(1, c.getNom());
	                 ps.setString(2, c.getTelephone());
	                 ps.setString(3, c.getEmail());
	                 ps.setString(4, c.getAdresse());

	                 if (c instanceof ContactPersonnel cp) {
	                     ps.setString(5, cp.getDateAnniversaire());
	                     ps.setString(6, cp.getRelation());
	                     ps.setNull(7, Types.VARCHAR);
	                     ps.setNull(8, Types.VARCHAR);
	                     ps.setNull(9, Types.VARCHAR);
	                 } else if (c instanceof ContactProfessionnel cpro) {
	                     ps.setNull(5, Types.VARCHAR);
	                     ps.setNull(6, Types.VARCHAR);
	                     ps.setString(7, cpro.getSociete());
	                     ps.setString(8, cpro.getPoste());
	                     ps.setNull(9, Types.VARCHAR);
	                 } else if (c instanceof ContactAutre ca) {
	                     ps.setNull(5, Types.VARCHAR);
	                     ps.setNull(6, Types.VARCHAR);
	                     ps.setNull(7, Types.VARCHAR);
	                     ps.setNull(8, Types.VARCHAR);
	                     ps.setString(9, ca.getNote());
	                 }

	                 ps.setInt(10, c.getId());
	                 ps.executeUpdate();
	             }
	         }

	         /**
	          * Supprime un contact par son id.
	          */
	         public void supprimer(int id) throws SQLException {
	             String sql = "DELETE FROM contacts WHERE id=?";
	             try (Connection conn = ConnexionBD.getConnexion();
	                  PreparedStatement ps = conn.prepareStatement(sql)) {
	                 ps.setInt(1, id);
	                 ps.executeUpdate();
	             }
	         }

	         /**
	          * Renvoie tous les contacts de la base, tous types confondus.
	          */
	         public List<Contact> listerTous() throws SQLException {
	             List<Contact> resultats = new ArrayList<>();
	             String sql = "SELECT * FROM contacts ORDER BY nom";

	             try (Connection conn = ConnexionBD.getConnexion();
	                  Statement st = conn.createStatement();
	                  ResultSet rs = st.executeQuery(sql)) {

	                 while (rs.next()) {
	                     resultats.add(construireContact(rs));
	                 }
	             }
	             return resultats;
	         }

	         /**
	          * Renvoie les contacts d'un type donne (Personnel / Professionnel / Autre).
	          */
	         public List<Contact> listerParType(String type) throws SQLException {
	             List<Contact> resultats = new ArrayList<>();
	             String sql = "SELECT * FROM contacts WHERE type_contact=? ORDER BY nom";

	             try (Connection conn = ConnexionBD.getConnexion();
	                  PreparedStatement ps = conn.prepareStatement(sql)) {
	                 ps.setString(1, type);
	                 try (ResultSet rs = ps.executeQuery()) {
	                     while (rs.next()) {
	                         resultats.add(construireContact(rs));
	                     }
	                 }
	             }
	             return resultats;
	         }

	         /**
	          * Recherche par nom, telephone ou email (recherche partielle avec LIKE).
	          */
	         public List<Contact> rechercher(String motCle) throws SQLException {
	             List<Contact> resultats = new ArrayList<>();
	             String sql = "SELECT * FROM contacts WHERE nom LIKE ? OR telephone LIKE ? OR email LIKE ? ORDER BY nom";
	             String cle = "%" + motCle + "%";

	             try (Connection conn = ConnexionBD.getConnexion();
	                  PreparedStatement ps = conn.prepareStatement(sql)) {
	                 ps.setString(1, cle);
	                 ps.setString(2, cle);
	                 ps.setString(3, cle);
	                 try (ResultSet rs = ps.executeQuery()) {
	                     while (rs.next()) {
	                         resultats.add(construireContact(rs));
	                     }
	                 }
	             }
	             return resultats;
	         }

	         /**
	          * Compte le nombre de contacts pour un type donne. Utilise pour
	          * alimenter le graphique en barres (CanvasStatistiques).
	          */
	         public int compterParType(String type) throws SQLException {
	             String sql = "SELECT COUNT(*) FROM contacts WHERE type_contact=?";
	             try (Connection conn = ConnexionBD.getConnexion();
	                  PreparedStatement ps = conn.prepareStatement(sql)) {
	                 ps.setString(1, type);
	                 try (ResultSet rs = ps.executeQuery()) {
	                     if (rs.next()) return rs.getInt(1);
	                 }
	             }
	             return 0;
	         }

	         /**
	          * Reconstruit le bon sous-type de Contact (Personnel / Professionnel /
	          * Autre) a  partir d'une ligne de resultat SQL. C'est ici qu'on retrouve
     * le polymorphisme : selon type_contact, on cree un objet different.
     */
    private Contact construireContact(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String type = rs.getString("type_contact");
        String nom = rs.getString("nom");
        String tel = rs.getString("telephone");
        String email = rs.getString("email");
        String adresse = rs.getString("adresse");
        
        switch (type) {
        case "Personnel":
            return new ContactPersonnel(id, nom, tel, email, adresse,
                    rs.getString("date_anniversaire"), rs.getString("relation"));
        case "Professionnel":
            return new ContactProfessionnel(id, nom, tel, email, adresse,
                    rs.getString("societe"), rs.getString("poste"));
        default:
            return new ContactAutre(id, nom, tel, email, adresse, rs.getString("note"));
    }
        
    }

}
