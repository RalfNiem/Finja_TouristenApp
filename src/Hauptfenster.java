import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Die komplette Oberflaeche in einer Datei (analog zu Buchverwaltung.java).
 * Jeder Reiter hat:
 *   oben:  Such-/Filterfeld (wo noetig)
 *   Mitte: Tabelle mit allen Eintraegen
 *   unten: Eingabefelder und Knoepfe Neu, Aendern, Loeschen
 */
public class Hauptfenster extends JFrame {

    private Datenzugriff dz = new Datenzugriff();

    // Modelle & Tabellen
    private DefaultTableModel modellTourist = new DefaultTableModel();
    private JTable tabelleTourist = new JTable(modellTourist);

    private DefaultTableModel modellOrt = new DefaultTableModel();
    private JTable tabelleOrt = new JTable(modellOrt);

    private DefaultTableModel modellBewertung = new DefaultTableModel();
    private JTable tabelleBewertung = new JTable(modellBewertung);

    private DefaultTableModel modellLand = new DefaultTableModel();
    private JTable tabelleLand = new JTable(modellLand);

    private DefaultTableModel modellAuswertung = new DefaultTableModel();
    private JTable tabelleAuswertung = new JTable(modellAuswertung);

    // Such- & Filterfelder
    private JTextField suchfeldOrt = new JTextField(20);
    private JTextField filterSprache = new JTextField(20);

    public Hauptfenster() {
        setTitle("Tourismus-Bewertungssystem");
        setSize(850, 550);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Touristen", erstelleTouristPanel());
        tabs.addTab("Sehenswuerdigkeiten", erstelleOrtPanel());
        tabs.addTab("Bewertungen", erstelleBewertungPanel());
        tabs.addTab("Laender", erstelleLandPanel());
        tabs.addTab("Auswertung", erstelleAuswertungPanel());

        add(tabs);
        aktualisiereAnsicht();
    }

    // Hilfsmethode: Fuellt ein DefaultTableModel aus einem QueryResult
    private void fuelleTabelle(DefaultTableModel modell, QueryResult qr) {
        modell.setRowCount(0);
        if (qr == null) return;
        modell.setColumnIdentifiers(qr.getColumnNames());
        String[][] daten = qr.getData();
        for (int i = 0; i < qr.getRowCount(); i++) {
            modell.addRow(daten[i]);
        }
    }

    public void aktualisiereAnsicht() {
        fuelleTabelle(modellTourist, dz.getTouristen());
        fuelleTabelle(modellOrt, dz.getSehenswuerdigkeiten(suchfeldOrt.getText()));
        fuelleTabelle(modellBewertung, dz.getBewertungen());
        fuelleTabelle(modellLand, dz.getLaender(filterSprache.getText()));
        fuelleTabelle(modellAuswertung, dz.getAuswertung());
    }

    // ==================== 1. TOURISTEN ====================
    private JPanel erstelleTouristPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(tabelleTourist), BorderLayout.CENTER);

        JTextField feldVorname = new JTextField();
        JTextField feldNachname = new JTextField();
        JTextField feldGeburt = new JTextField();

        // Klick auf Zeile fuellt die Eingabefelder
        tabelleTourist.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelleTourist.getSelectedRow();
            if (row >= 0) {
                feldVorname.setText(String.valueOf(modellTourist.getValueAt(row, 1)));
                feldNachname.setText(String.valueOf(modellTourist.getValueAt(row, 2)));
                feldGeburt.setText(String.valueOf(modellTourist.getValueAt(row, 3)));
            }
        });

        JPanel unten = new JPanel(new BorderLayout());
        JPanel eingabe = new JPanel(new GridLayout(3, 2));
        eingabe.add(new JLabel("Vorname:"));
        eingabe.add(feldVorname);
        eingabe.add(new JLabel("Nachname:"));
        eingabe.add(feldNachname);
        eingabe.add(new JLabel("Geburtsdatum (YYYY-MM-DD):"));
        eingabe.add(feldGeburt);

        JPanel knoepfe = new JPanel();
        JButton btnNeu = new JButton("Neu");
        JButton btnAendern = new JButton("Aendern");
        JButton btnLoeschen = new JButton("Loeschen");

        btnNeu.addActionListener(e -> {
            dz.addTourist(feldVorname.getText(), feldNachname.getText(), feldGeburt.getText());
            aktualisiereAnsicht();
        });

        btnAendern.addActionListener(e -> {
            int row = tabelleTourist.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(modellTourist.getValueAt(row, 0)));
            dz.updateTourist(id, feldVorname.getText(), feldNachname.getText(), feldGeburt.getText());
            aktualisiereAnsicht();
        });

        btnLoeschen.addActionListener(e -> {
            int row = tabelleTourist.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(modellTourist.getValueAt(row, 0)));
            dz.deleteTourist(id);
            aktualisiereAnsicht();
        });

        knoepfe.add(btnNeu);
        knoepfe.add(btnAendern);
        knoepfe.add(btnLoeschen);

        unten.add(eingabe, BorderLayout.CENTER);
        unten.add(knoepfe, BorderLayout.SOUTH);
        panel.add(unten, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== 2. SEHENSWUERDIGKEITEN ====================
    private JPanel erstelleOrtPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // oben: Suchfeld mit Knopf
        JPanel oben = new JPanel();
        oben.add(new JLabel("Suche (Name/Stadt):"));
        oben.add(suchfeldOrt);
        JButton btnSuchen = new JButton("Suchen");
        btnSuchen.addActionListener(e -> aktualisiereAnsicht());
        oben.add(btnSuchen);
        panel.add(oben, BorderLayout.NORTH);

        // Mitte: Tabelle
        panel.add(new JScrollPane(tabelleOrt), BorderLayout.CENTER);

        // unten: Eingabefelder + Knoepfe
        JTextField feldName = new JTextField();
        JTextField feldStadt = new JTextField();
        JTextField feldPreis = new JTextField();
        JTextField feldLandID = new JTextField();

        tabelleOrt.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelleOrt.getSelectedRow();
            if (row >= 0) {
                feldName.setText(String.valueOf(modellOrt.getValueAt(row, 1)));
                feldStadt.setText(String.valueOf(modellOrt.getValueAt(row, 2)));
                feldPreis.setText(String.valueOf(modellOrt.getValueAt(row, 3)));
                feldLandID.setText(String.valueOf(modellOrt.getValueAt(row, 4)));
            }
        });

        JPanel unten = new JPanel(new BorderLayout());
        JPanel eingabe = new JPanel(new GridLayout(4, 2));
        eingabe.add(new JLabel("Name:"));
        eingabe.add(feldName);
        eingabe.add(new JLabel("Stadt:"));
        eingabe.add(feldStadt);
        eingabe.add(new JLabel("Eintrittspreis:"));
        eingabe.add(feldPreis);
        eingabe.add(new JLabel("Land-ID (siehe Reiter Laender):"));
        eingabe.add(feldLandID);

        JPanel knoepfe = new JPanel();
        JButton btnNeu = new JButton("Neu");
        JButton btnAendern = new JButton("Aendern");
        JButton btnLoeschen = new JButton("Loeschen");

        btnNeu.addActionListener(e -> {
            try {
                int landID = Integer.parseInt(feldLandID.getText().trim());
                dz.addSehenswuerdigkeit(feldName.getText(), feldStadt.getText(), feldPreis.getText(), landID);
                aktualisiereAnsicht();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Bitte eine gueltige Zahl als Land-ID eingeben!");
            }
        });

        btnAendern.addActionListener(e -> {
            int row = tabelleOrt.getSelectedRow();
            if (row < 0) return;
            try {
                int id = Integer.parseInt(String.valueOf(modellOrt.getValueAt(row, 0)));
                int landID = Integer.parseInt(feldLandID.getText().trim());
                dz.updateSehenswuerdigkeit(id, feldName.getText(), feldStadt.getText(), feldPreis.getText(), landID);
                aktualisiereAnsicht();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Bitte eine gueltige Zahl als Land-ID eingeben!");
            }
        });

        btnLoeschen.addActionListener(e -> {
            int row = tabelleOrt.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(modellOrt.getValueAt(row, 0)));
            dz.deleteSehenswuerdigkeit(id);
            aktualisiereAnsicht();
        });

        knoepfe.add(btnNeu);
        knoepfe.add(btnAendern);
        knoepfe.add(btnLoeschen);

        unten.add(eingabe, BorderLayout.CENTER);
        unten.add(knoepfe, BorderLayout.SOUTH);
        panel.add(unten, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== 3. BEWERTUNGEN ====================
    private JPanel erstelleBewertungPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(tabelleBewertung), BorderLayout.CENTER);

        JTextField feldTouristID = new JTextField();
        JTextField feldOrtID = new JTextField();
        JTextField feldSterne = new JTextField();
        JTextField feldKommentar = new JTextField();

        tabelleBewertung.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelleBewertung.getSelectedRow();
            if (row >= 0) {
                feldTouristID.setText(String.valueOf(modellBewertung.getValueAt(row, 1)));
                feldOrtID.setText(String.valueOf(modellBewertung.getValueAt(row, 3)));
                feldSterne.setText(String.valueOf(modellBewertung.getValueAt(row, 5)));
                feldKommentar.setText(String.valueOf(modellBewertung.getValueAt(row, 6)));
            }
        });

        JPanel unten = new JPanel(new BorderLayout());
        JPanel eingabe = new JPanel(new GridLayout(4, 2));
        eingabe.add(new JLabel("Tourist-ID:"));
        eingabe.add(feldTouristID);
        eingabe.add(new JLabel("Sehenswuerdigkeit-ID:"));
        eingabe.add(feldOrtID);
        eingabe.add(new JLabel("Sterne (1-5):"));
        eingabe.add(feldSterne);
        eingabe.add(new JLabel("Kommentar:"));
        eingabe.add(feldKommentar);

        JPanel knoepfe = new JPanel();
        JButton btnNeu = new JButton("Neu");
        JButton btnAendern = new JButton("Aendern");
        JButton btnLoeschen = new JButton("Loeschen");

        btnNeu.addActionListener(e -> {
            try {
                int tID = Integer.parseInt(feldTouristID.getText().trim());
                int oID = Integer.parseInt(feldOrtID.getText().trim());
                int sterne = Integer.parseInt(feldSterne.getText().trim());
                dz.addBewertung(sterne, feldKommentar.getText(), tID, oID);
                aktualisiereAnsicht();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Bitte gueltige Zahlen fuer IDs und Sterne (1-5) eingeben!");
            }
        });

        btnAendern.addActionListener(e -> {
            int row = tabelleBewertung.getSelectedRow();
            if (row < 0) return;
            try {
                int id = Integer.parseInt(String.valueOf(modellBewertung.getValueAt(row, 0)));
                int sterne = Integer.parseInt(feldSterne.getText().trim());
                dz.updateBewertung(id, sterne, feldKommentar.getText());
                aktualisiereAnsicht();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Bitte eine Zahl zwischen 1 und 5 fuer Sterne eingeben!");
            }
        });

        btnLoeschen.addActionListener(e -> {
            int row = tabelleBewertung.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(modellBewertung.getValueAt(row, 0)));
            dz.deleteBewertung(id);
            aktualisiereAnsicht();
        });

        knoepfe.add(btnNeu);
        knoepfe.add(btnAendern);
        knoepfe.add(btnLoeschen);

        unten.add(eingabe, BorderLayout.CENTER);
        unten.add(knoepfe, BorderLayout.SOUTH);
        panel.add(unten, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== 4. LAENDER + SPRACHFILTER ====================
    private JPanel erstelleLandPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        JPanel oben = new JPanel();
        oben.add(new JLabel("Nach Sprache filtern:"));
        oben.add(filterSprache);
        JButton btnFiltern = new JButton("Filtern");
        btnFiltern.addActionListener(e -> aktualisiereAnsicht());
        oben.add(btnFiltern);
        panel.add(oben, BorderLayout.NORTH);

        panel.add(new JScrollPane(tabelleLand), BorderLayout.CENTER);

        JTextField feldName = new JTextField();
        JTextField feldKontinent = new JTextField();
        JTextField feldSprache = new JTextField();

        tabelleLand.getSelectionModel().addListSelectionListener(e -> {
            int row = tabelleLand.getSelectedRow();
            if (row >= 0) {
                feldName.setText(String.valueOf(modellLand.getValueAt(row, 1)));
                feldKontinent.setText(String.valueOf(modellLand.getValueAt(row, 2)));
                feldSprache.setText(String.valueOf(modellLand.getValueAt(row, 3)));
            }
        });

        JPanel unten = new JPanel(new BorderLayout());
        JPanel eingabe = new JPanel(new GridLayout(3, 2));
        eingabe.add(new JLabel("Land:"));
        eingabe.add(feldName);
        eingabe.add(new JLabel("Kontinent:"));
        eingabe.add(feldKontinent);
        eingabe.add(new JLabel("Sprache:"));
        eingabe.add(feldSprache);

        JPanel knoepfe = new JPanel();
        JButton btnNeu = new JButton("Neu");
        JButton btnAendern = new JButton("Aendern");
        JButton btnLoeschen = new JButton("Loeschen");

        btnNeu.addActionListener(e -> {
            dz.addLand(feldName.getText(), feldKontinent.getText(), feldSprache.getText());
            aktualisiereAnsicht();
        });

        btnAendern.addActionListener(e -> {
            int row = tabelleLand.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(modellLand.getValueAt(row, 0)));
            dz.updateLand(id, feldName.getText(), feldKontinent.getText(), feldSprache.getText());
            aktualisiereAnsicht();
        });

        btnLoeschen.addActionListener(e -> {
            int row = tabelleLand.getSelectedRow();
            if (row < 0) return;
            int id = Integer.parseInt(String.valueOf(modellLand.getValueAt(row, 0)));
            dz.deleteLand(id);
            aktualisiereAnsicht();
        });

        knoepfe.add(btnNeu);
        knoepfe.add(btnAendern);
        knoepfe.add(btnLoeschen);

        unten.add(eingabe, BorderLayout.CENTER);
        unten.add(knoepfe, BorderLayout.SOUTH);
        panel.add(unten, BorderLayout.SOUTH);
        return panel;
    }

    // ==================== 5. AUSWERTUNG ====================
    private JPanel erstelleAuswertungPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(tabelleAuswertung), BorderLayout.CENTER);

        JButton btnAktualisieren = new JButton("Auswertung aktualisieren");
        btnAktualisieren.addActionListener(e -> aktualisiereAnsicht());
        panel.add(btnAktualisieren, BorderLayout.SOUTH);
        return panel;
    }

    public static void main(String[] args) {
        new Hauptfenster().setVisible(true);
    }
}
