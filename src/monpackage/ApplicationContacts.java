package monpackage;

import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.SQLException;
import java.util.List;


public class ApplicationContacts extends JFrame {

    private static final Color VERT = new Color(26, 82, 118);
    private static final Color BLEU = new Color(46, 134, 193);
    private static final Color OR = new Color(212, 172, 13);
    private static final Color FOND = new Color(244, 246, 247);
    private static final Color VERT_OK = new Color(30, 132, 73);
    private static final Color ROUGE = new Color(192, 57, 43);
    private static final Color GRIS_TEXTE = new Color(90, 90, 90);
    private static final Font POLICE_LABEL = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font POLICE_CHAMP = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font POLICE_BOUTON = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font POLICE_TITRE = new Font("Segoe UI", Font.BOLD, 15);

    private ContactDAO dao = new ContactDAO();

    private List<Contact> contactsAffiches;
    private DefaultListModel<String> modeleListe;
    private JList<String> listeAffichage;
    private CanvasStatistiques canvasStats;

    private JComboBox<String> choixType;
    private JTextField champNom, champTel, champEmail, champAdresse;
    private JTextField champAnniversaire, champRelation;
    private JTextField champSociete, champPoste;
    private JTextField champNote;
    private JPanel panelChampsSpecifiques;
    private CardLayout cardLayout;

    private JTextField champRecherche;
    private JLabel labelStatut;
    private JLabel labelEntete;

    private int idContactSelectionne = -1;

    public ApplicationContacts() {
        super("Gestion de Contacts - ESCEP Niger");
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignore) { /* on garde le look par defaut si indisponible */ }

        construireInterface();
        chargerTousLesContacts();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(880, 600));
        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ================================================================
    // CONSTRUCTION DE L'INTERFACE
    // ================================================================

    private void construireInterface() {
        getContentPane().setBackground(FOND);
        setLayout(new BorderLayout());

        setJMenuBar(construireMenuBar());
        add(construireBandeau(), BorderLayout.NORTH);

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                construireZoneGauche(), construireZoneDroite());
        split.setDividerLocation(360);
        split.setBorder(null);
        split.setBackground(FOND);
        add(split, BorderLayout.CENTER);

        add(construireBarreStatut(), BorderLayout.SOUTH);
    }

   
    private JMenuBar construireMenuBar() {
        JMenuBar barre = new JMenuBar();

        JMenu menuContact = new JMenu("Contact");
        JMenuItem itemAjouter = new JMenuItem("Ajouter");
        JMenuItem itemQuitter = new JMenuItem("Quitter");
        itemAjouter.addActionListener(e -> ajouterContact());
        itemQuitter.addActionListener(e -> System.exit(0));
        menuContact.add(itemAjouter);
        menuContact.addSeparator();
        menuContact.add(itemQuitter);

        JMenu menuOperations = new JMenu("Operations");
        JMenuItem itemModifier = new JMenuItem("Modifier le contact selectionne");
        JMenuItem itemSupprimer = new JMenuItem("Supprimer le contact selectionne");
        itemModifier.addActionListener(e -> modifierContact());
        itemSupprimer.addActionListener(e -> supprimerContact());
        menuOperations.add(itemModifier);
        menuOperations.add(itemSupprimer);

        JMenu menuStatistiques = new JMenu("Statistiques");
        JMenuItem itemActualiser = new JMenuItem("Actualiser le graphique");
        itemActualiser.addActionListener(e -> majGraphique());
        menuStatistiques.add(itemActualiser);

        JMenu menuAide = new JMenu("Aide");
        JMenuItem itemAPropos = new JMenuItem("A propos");
        itemAPropos.addActionListener(e -> JOptionPane.showMessageDialog(this,
                "Gestion de Contacts\nProjet individuel - ESCEP Niger\nJava (POO) + JDBC + Swing",
                "A propos", JOptionPane.INFORMATION_MESSAGE));
        menuAide.add(itemAPropos);

        barre.add(menuContact);
        barre.add(menuOperations);
        barre.add(menuStatistiques);
        barre.add(menuAide);
        return barre;
    }

    private JPanel construireBandeau() {
        JPanel bandeau = new JPanel(new BorderLayout());
        bandeau.setBackground(VERT);
        bandeau.setBorder(new MatteBorder(0, 0, 4, 0, OR));

        JLabel titre = new JLabel("   Carnet de Contacts  —  ESCEP Niger");
        titre.setFont(new Font("Segoe UI", Font.BOLD, 21));
        titre.setForeground(Color.WHITE);
        titre.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));

        bandeau.add(titre, BorderLayout.CENTER);
        return bandeau;
    }

    private JPanel construireZoneGauche() {
        JPanel panelGauche = new JPanel(new BorderLayout(0, 10));
        panelGauche.setBackground(FOND);
        panelGauche.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 8));

        // ---- Recherche ----
        JPanel panelRecherche = new JPanel(new BorderLayout(6, 0));
        panelRecherche.setBackground(FOND);
        champRecherche = new JTextField();
        champRecherche.setFont(POLICE_CHAMP);
        JButton btnRechercher = creerBouton("Rechercher", BLEU);
        panelRecherche.add(champRecherche, BorderLayout.CENTER);
        panelRecherche.add(btnRechercher, BorderLayout.EAST);

     
        JPanel carteListe = new JPanel(new BorderLayout());
        carteListe.setBackground(Color.WHITE);
        carteListe.setBorder(new CompoundBorder(
                new LineBorder(new Color(220, 224, 227), 1),
                BorderFactory.createEmptyBorder(0, 0, 0, 0)));

        JLabel titreListe = new JLabel("   Contacts");
        titreListe.setOpaque(true);
        titreListe.setBackground(VERT);
        titreListe.setForeground(Color.WHITE);
        titreListe.setFont(POLICE_TITRE);
        titreListe.setBorder(BorderFactory.createEmptyBorder(8, 6, 8, 6));

        modeleListe = new DefaultListModel<>();
        listeAffichage = new JList<>(modeleListe);
        listeAffichage.setFont(POLICE_CHAMP);
        listeAffichage.setSelectionBackground(BLEU);
        listeAffichage.setSelectionForeground(Color.WHITE);
        listeAffichage.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) afficherContactSelectionne();
        });
        JScrollPane scrollListe = new JScrollPane(listeAffichage);
        scrollListe.setBorder(null);

        carteListe.add(titreListe, BorderLayout.NORTH);
        carteListe.add(scrollListe, BorderLayout.CENTER);

        // ---- Filtres ----
        JPanel panelFiltres = new JPanel(new GridLayout(1, 4, 6, 0));
        panelFiltres.setBackground(FOND);
        JButton btnTous = creerBouton("Tous", VERT);
        JButton btnPersonnel = creerBouton("Personnel", BLEU);
        JButton btnProfessionnel = creerBouton("Pro", VERT_OK);
        JButton btnAutre = creerBouton("Autre", OR);
        panelFiltres.add(btnTous);
        panelFiltres.add(btnPersonnel);
        panelFiltres.add(btnProfessionnel);
        panelFiltres.add(btnAutre);

        // ---- Graphique (carte blanche) ----
        JPanel carteGraph = new JPanel(new BorderLayout());
        carteGraph.setBackground(Color.WHITE);
        carteGraph.setBorder(new LineBorder(new Color(220, 224, 227), 1));
        canvasStats = new CanvasStatistiques();
        canvasStats.setPreferredSize(new Dimension(0, 190));
        carteGraph.add(canvasStats, BorderLayout.CENTER);

        JPanel panelListeEtGraph = new JPanel(new BorderLayout(0, 10));
        panelListeEtGraph.setBackground(FOND);
        panelListeEtGraph.add(carteListe, BorderLayout.CENTER);
        panelListeEtGraph.add(carteGraph, BorderLayout.SOUTH);

        panelGauche.add(panelRecherche, BorderLayout.NORTH);
        panelGauche.add(panelListeEtGraph, BorderLayout.CENTER);
        panelGauche.add(panelFiltres, BorderLayout.SOUTH);

        btnRechercher.addActionListener(e -> rechercher());
        btnTous.addActionListener(e -> chargerTousLesContacts());
        btnPersonnel.addActionListener(e -> chargerParType("Personnel"));
        btnProfessionnel.addActionListener(e -> chargerParType("Professionnel"));
        btnAutre.addActionListener(e -> chargerParType("Autre"));

        return panelGauche;
    }

    private JPanel construireZoneDroite() {
        JPanel panelDroite = new JPanel(new BorderLayout(0, 12));
        panelDroite.setBackground(FOND);
        panelDroite.setBorder(BorderFactory.createEmptyBorder(14, 8, 14, 14));

     
        labelEntete = new JLabel("Fiche contact", SwingConstants.LEFT);
        labelEntete.setFont(new Font("Segoe UI", Font.BOLD, 18));
        labelEntete.setForeground(new Color(211, 84, 0));
        labelEntete.setBorder(BorderFactory.createEmptyBorder(4, 4, 10, 4));

        // ---- Carte formulaire ----
        JPanel carteFormulaire = new JPanel(new BorderLayout());
        carteFormulaire.setBackground(Color.WHITE);
        carteFormulaire.setBorder(new CompoundBorder(
                new LineBorder(new Color(220, 224, 227), 1),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)));

        JPanel formulaire = new JPanel(new GridBagLayout());
        formulaire.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 4, 6, 10);
        gbc.anchor = GridBagConstraints.WEST;

        int ligne = 0;
        gbc.gridx = 0; gbc.gridy = ligne; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        formulaire.add(creerLabel("Type :"), gbc);
        choixType = new JComboBox<>(new String[]{"Personnel", "Professionnel", "Autre"});
        choixType.setFont(POLICE_CHAMP);
        choixType.addActionListener(e -> cardLayout.show(panelChampsSpecifiques, (String) choixType.getSelectedItem()));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        formulaire.add(choixType, gbc);
        ligne++;

        champNom = ajouterLigneFormulaire(formulaire, gbc, ligne++, "Nom :");
        champTel = ajouterLigneFormulaire(formulaire, gbc, ligne++, "Telephone :");
        champEmail = ajouterLigneFormulaire(formulaire, gbc, ligne++, "Email :");
        champAdresse = ajouterLigneFormulaire(formulaire, gbc, ligne++, "Adresse :");

        cardLayout = new CardLayout();
        panelChampsSpecifiques = new JPanel(cardLayout);
        panelChampsSpecifiques.setBackground(Color.WHITE);

        JPanel cartePersonnel = new JPanel(new GridBagLayout());
        cartePersonnel.setBackground(Color.WHITE);
        GridBagConstraints gbcP = new GridBagConstraints();
        gbcP.insets = new Insets(6, 4, 6, 10);
        gbcP.anchor = GridBagConstraints.WEST;
        champAnniversaire = ajouterLigneFormulaire(cartePersonnel, gbcP, 0, "Anniversaire :");
        champRelation = ajouterLigneFormulaire(cartePersonnel, gbcP, 1, "Relation :");

        JPanel carteProfessionnel = new JPanel(new GridBagLayout());
        carteProfessionnel.setBackground(Color.WHITE);
        GridBagConstraints gbcPro = new GridBagConstraints();
        gbcPro.insets = new Insets(6, 4, 6, 10);
        gbcPro.anchor = GridBagConstraints.WEST;
        champSociete = ajouterLigneFormulaire(carteProfessionnel, gbcPro, 0, "Societe :");
        champPoste = ajouterLigneFormulaire(carteProfessionnel, gbcPro, 1, "Poste :");

        JPanel carteAutre = new JPanel(new GridBagLayout());
        carteAutre.setBackground(Color.WHITE);
        GridBagConstraints gbcA = new GridBagConstraints();
        gbcA.insets = new Insets(6, 4, 6, 10);
        gbcA.anchor = GridBagConstraints.WEST;
        champNote = ajouterLigneFormulaire(carteAutre, gbcA, 0, "Note :");

        panelChampsSpecifiques.add(cartePersonnel, "Personnel");
        panelChampsSpecifiques.add(carteProfessionnel, "Professionnel");
        panelChampsSpecifiques.add(carteAutre, "Autre");

        JPanel blocFormulaires = new JPanel(new BorderLayout(0, 4));
        blocFormulaires.setBackground(Color.WHITE);
        blocFormulaires.add(formulaire, BorderLayout.NORTH);
        blocFormulaires.add(panelChampsSpecifiques, BorderLayout.CENTER);

        carteFormulaire.add(blocFormulaires, BorderLayout.CENTER);

        // ---- Boutons d'action ----
        JPanel panelBoutons = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        panelBoutons.setBackground(FOND);
        JButton btnAjouter = creerBouton("Ajouter", VERT_OK);
        JButton btnModifier = creerBouton("Modifier", BLEU);
        JButton btnSupprimer = creerBouton("Supprimer", ROUGE);
      //  JButton btnSauvegarder = creerBouton("Sauvegarder", VERT);
        JButton btnVider = creerBouton("Vider", new Color(120, 120, 120));
        panelBoutons.add(btnAjouter);
        panelBoutons.add(btnModifier);
        panelBoutons.add(btnSupprimer);
      //  panelBoutons.add(btnSauvegarder);
        panelBoutons.add(btnVider);

        JPanel centre = new JPanel(new BorderLayout(0, 10));
        centre.setBackground(FOND);
        centre.add(labelEntete, BorderLayout.NORTH);
        centre.add(carteFormulaire, BorderLayout.CENTER);

        panelDroite.add(centre, BorderLayout.CENTER);
        panelDroite.add(panelBoutons, BorderLayout.SOUTH);

        btnAjouter.addActionListener(e -> ajouterContact());
        btnModifier.addActionListener(e -> modifierContact());
        btnSupprimer.addActionListener(e -> supprimerContact());
      //  btnSauvegarder.addActionListener(e -> sauvegarder());
        btnVider.addActionListener(e -> viderFormulaire());

        return panelDroite;
    }

    private JPanel construireBarreStatut() {
        JPanel barreStatut = new JPanel(new BorderLayout());
        barreStatut.setBackground(new Color(236, 240, 241));
        barreStatut.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        labelStatut = new JLabel(" ");
        labelStatut.setFont(new Font("Segoe UI", Font.BOLD, 12));
        labelStatut.setForeground(VERT_OK);
        barreStatut.add(labelStatut, BorderLayout.WEST);
        return barreStatut;
    }

    // ----------------------------------------------------------------
    // Aides de construction
    // ----------------------------------------------------------------

    private JTextField ajouterLigneFormulaire(JPanel conteneur, GridBagConstraints gbc, int ligne, String texteLabel) {
        gbc.gridx = 0; gbc.gridy = ligne; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        conteneur.add(creerLabel(texteLabel), gbc);

        JTextField champ = new JTextField(22);
        champ.setFont(POLICE_CHAMP);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1;
        conteneur.add(champ, gbc);
        return champ;
    }

    private JLabel creerLabel(String texte) {
        JLabel l = new JLabel(texte);
        l.setFont(POLICE_LABEL);
        l.setForeground(GRIS_TEXTE);
        return l;
    }

    /** Bouton Swing colore avec effet de survol (changement de teinte au passage de la souris). */
    private JButton creerBouton(String texte, Color couleur) {
        JButton bouton = new JButton(texte);
        bouton.setFont(POLICE_BOUTON);
        bouton.setBackground(couleur);
        bouton.setForeground(Color.BLACK);
        bouton.setFocusPainted(false);
        bouton.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        bouton.setOpaque(true);
        bouton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        Color couleurSurvol = couleur.darker();
        bouton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) { bouton.setBackground(couleurSurvol); }
            @Override
            public void mouseExited(MouseEvent e) { bouton.setBackground(couleur); }
        });
        return bouton;
    }

    // ================================================================
    // CHARGEMENT ET AFFICHAGE
    // ================================================================

    private void chargerTousLesContacts() {
        try {
            contactsAffiches = dao.listerTous();
            remplirListeAffichage();
            majGraphique();
            afficherStatut(contactsAffiches.size() + " contact(s) charge(s).");
        } catch (SQLException e) {
            afficherErreur("Erreur de chargement : " + e.getMessage());
        }
    }

    private void chargerParType(String type) {
        try {
            contactsAffiches = dao.listerParType(type);
            remplirListeAffichage();
            afficherStatut(contactsAffiches.size() + " contact(s) de type " + type + ".");
        } catch (SQLException e) {
            afficherErreur("Erreur : " + e.getMessage());
        }
    }

    private void rechercher() {
        String motCle = champRecherche.getText().trim();
        if (motCle.isEmpty()) {
            chargerTousLesContacts();
            return;
        }
        try {
            contactsAffiches = dao.rechercher(motCle);
            remplirListeAffichage();
            afficherStatut(contactsAffiches.size() + " resultat(s) pour \"" + motCle + "\".");
        } catch (SQLException e) {
            afficherErreur("Erreur de recherche : " + e.getMessage());
        }
    }

    private void remplirListeAffichage() {
        modeleListe.clear();
        for (Contact c : contactsAffiches) {
            modeleListe.addElement(c.resume());
        }
    }

    private void majGraphique() {
        try {
            int nbP = dao.compterParType("Personnel");
            int nbPro = dao.compterParType("Professionnel");
            int nbA = dao.compterParType("Autre");
            canvasStats.majDonnees(nbP, nbPro, nbA);
        } catch (SQLException e) {
            afficherErreur("Erreur statistiques : " + e.getMessage());
        }
    }

    private void afficherContactSelectionne() {
        int index = listeAffichage.getSelectedIndex();
        if (index < 0 || index >= contactsAffiches.size()) return;

        Contact c = contactsAffiches.get(index);
        idContactSelectionne = c.getId();
        labelEntete.setText("Contact : " + c.getNom());

        champNom.setText(c.getNom());
        champTel.setText(c.getTelephone());
        champEmail.setText(c.getEmail());
        champAdresse.setText(c.getAdresse());

        choixType.setSelectedItem(c.typeContact());
        cardLayout.show(panelChampsSpecifiques, c.typeContact());

        champAnniversaire.setText("");
        champRelation.setText("");
        champSociete.setText("");
        champPoste.setText("");
        champNote.setText("");

        if (c instanceof ContactPersonnel cp) {
            champAnniversaire.setText(cp.getDateAnniversaire());
            champRelation.setText(cp.getRelation());
        } else if (c instanceof ContactProfessionnel cpro) {
            champSociete.setText(cpro.getSociete());
            champPoste.setText(cpro.getPoste());
        } else if (c instanceof ContactAutre ca) {
            champNote.setText(ca.getNote());
        }
    }

    // ================================================================
    // ACTIONS CRUD
    // ================================================================

    private Contact construireContactDepuisFormulaire(int id) {
        String type = (String) choixType.getSelectedItem();
        String nom = champNom.getText().trim();
        String tel = champTel.getText().trim();
        String email = champEmail.getText().trim();
        String adresse = champAdresse.getText().trim();

        switch (type) {
            case "Personnel":
                return new ContactPersonnel(id, nom, tel, email, adresse,
                        champAnniversaire.getText().trim(), champRelation.getText().trim());
            case "Professionnel":
                return new ContactProfessionnel(id, nom, tel, email, adresse,
                        champSociete.getText().trim(), champPoste.getText().trim());
            default:
                return new ContactAutre(id, nom, tel, email, adresse, champNote.getText().trim());
        }
    }

    private void ajouterContact() {
        if (champNom.getText().trim().isEmpty()) {
            afficherErreur("Le nom est obligatoire.");
            return;
        }
        try {
            Contact nouveau = construireContactDepuisFormulaire(0);
            dao.ajouter(nouveau);
            afficherStatut("Contact ajoute : " + nouveau.getNom());
            viderFormulaire();
            chargerTousLesContacts();
        } catch (SQLException e) {
            afficherErreur("Erreur d'ajout : " + e.getMessage());
        }
    }

    private void modifierContact() {
        if (idContactSelectionne == -1) {
            afficherErreur("Selectionnez d'abord un contact dans la liste.");
            return;
        }
        try {
            Contact modifie = construireContactDepuisFormulaire(idContactSelectionne);
            dao.modifier(modifie);
            afficherStatut("Contact modifie : " + modifie.getNom());
            chargerTousLesContacts();
        } catch (SQLException e) {
            afficherErreur("Erreur de modification : " + e.getMessage());
        }
    }

    private void supprimerContact() {
        if (idContactSelectionne == -1) {
            afficherErreur("Selectionnez d'abord un contact dans la liste.");
            return;
        }
        try {
            dao.supprimer(idContactSelectionne);
            afficherStatut("Contact supprime.");
            viderFormulaire();
            chargerTousLesContacts();
        } catch (SQLException e) {
            afficherErreur("Erreur de suppression : " + e.getMessage());
        }
    }

    /**
     * Bouton "Sauvegarder" : avec JDBC, chaque Ajouter/Modifier/Supprimer
     * ecrit deja directement dans MySQL. Ce bouton relance un chargement
     * complet depuis la base pour confirmer que tout est synchronise.
     
    private void sauvegarder() {
        chargerTousLesContacts();
        afficherStatut("Donnees synchronisees avec la base MySQL.");
    }*/

    private void viderFormulaire() {
        champNom.setText("");
        champTel.setText("");
        champEmail.setText("");
        champAdresse.setText("");
        champAnniversaire.setText("");
        champRelation.setText("");
        champSociete.setText("");
        champPoste.setText("");
        champNote.setText("");
        idContactSelectionne = -1;
        labelEntete.setText("Fiche contact");
        listeAffichage.clearSelection();
    }

    // ================================================================
    // MESSAGES DE STATUT
    // ================================================================

    private void afficherStatut(String message) {
        labelStatut.setForeground(VERT_OK);
        labelStatut.setText("  " + message);
    }

    private void afficherErreur(String message) {
        labelStatut.setForeground(ROUGE);
        labelStatut.setText("  " + message);
    }

    // ================================================================
    // POINT D'ENTREE
    // ================================================================

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ApplicationContacts::new);
    }
}
