public class Datenzugriff {
    private DatabaseConnector db;

    public Datenzugriff() {
        db = new DatabaseConnector("", 0, "tourismus.db", "", "");
        db.executeStatement("PRAGMA foreign_keys = ON;");
        erstelleTabellen();
        fuegeBeispieldatenEin();
    }

    // Hilfsmethode gegen Fehler bei Apostrophen (z.B. "McDonald's")
    private String esc(String text) {
        return text == null ? "" : text.replace("'", "''");
    }

    private void erstelleTabellen() {
        db.executeStatement(
            "CREATE TABLE IF NOT EXISTS tourist (" +
            "touristID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "vorname TEXT NOT NULL, " +
            "nachname TEXT NOT NULL, " +
            "geburtsdatum TEXT);"
        );

        db.executeStatement(
            "CREATE TABLE IF NOT EXISTS land (" +
            "landID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "kontinent TEXT NOT NULL, " +
            "sprache TEXT NOT NULL);"
        );

        db.executeStatement(
            "CREATE TABLE IF NOT EXISTS sehenswuerdigkeit (" +
            "sehenswuerdigkeitID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "name TEXT NOT NULL, " +
            "stadt TEXT NOT NULL, " +
            "eintrittspreis TEXT, " +
            "landID INTEGER NOT NULL, " +
            "FOREIGN KEY (landID) REFERENCES land(landID) ON DELETE CASCADE);"
        );

        db.executeStatement(
            "CREATE TABLE IF NOT EXISTS bewertung (" +
            "bewertungID INTEGER PRIMARY KEY AUTOINCREMENT, " +
            "sterne INTEGER NOT NULL CHECK(sterne BETWEEN 1 AND 5), " +
            "kommentar TEXT, " +
            "touristID INTEGER NOT NULL, " +
            "sehenswuerdigkeitID INTEGER NOT NULL, " +
            "FOREIGN KEY (touristID) REFERENCES tourist(touristID) ON DELETE CASCADE, " +
            "FOREIGN KEY (sehenswuerdigkeitID) REFERENCES sehenswuerdigkeit(sehenswuerdigkeitID) ON DELETE CASCADE);"
        );
    }

    private void fuegeBeispieldatenEin() {
        db.executeStatement("SELECT COUNT(*) FROM land;");
        QueryResult qr = db.getCurrentQueryResult();
        if (qr != null && qr.getRowCount() > 0 && Integer.parseInt(qr.getData()[0][0]) > 0) {
            return;
        }

        db.executeStatement("INSERT INTO land (name, kontinent, sprache) VALUES ('USA', 'Nordamerika', 'Englisch');");
        db.executeStatement("INSERT INTO land (name, kontinent, sprache) VALUES ('Frankreich', 'Europa', 'Franzoesisch');");
        db.executeStatement("INSERT INTO land (name, kontinent, sprache) VALUES ('Deutschland', 'Europa', 'Deutsch');");

        db.executeStatement("INSERT INTO tourist (vorname, nachname, geburtsdatum) VALUES ('Max', 'Mustermann', '1995-05-12');");
        db.executeStatement("INSERT INTO tourist (vorname, nachname, geburtsdatum) VALUES ('Erika', 'Musterfrau', '1998-09-23');");

        db.executeStatement("INSERT INTO sehenswuerdigkeit (name, stadt, eintrittspreis, landID) VALUES ('Freiheitsstatue', 'New York', '25$', 1);");
        db.executeStatement("INSERT INTO sehenswuerdigkeit (name, stadt, eintrittspreis, landID) VALUES ('Eiffelturm', 'Paris', '29€', 2);");
        db.executeStatement("INSERT INTO sehenswuerdigkeit (name, stadt, eintrittspreis, landID) VALUES ('Koelner Dom', 'Koeln', 'Kostenlos', 3);");

        db.executeStatement("INSERT INTO bewertung (sterne, kommentar, touristID, sehenswuerdigkeitID) VALUES (3, 'Beeindruckend, aber sehr voll.', 1, 1);");
        db.executeStatement("INSERT INTO bewertung (sterne, kommentar, touristID, sehenswuerdigkeitID) VALUES (5, 'Tolle Aussicht!', 2, 2);");
        db.executeStatement("INSERT INTO bewertung (sterne, kommentar, touristID, sehenswuerdigkeitID) VALUES (4, 'Sehr schoen.', 1, 2);");
    }

    public String getFehler() {
        return db.getErrorMessage();
    }

    // ==================== TOURIST ====================
    public QueryResult getTouristen() {
        db.executeStatement("SELECT touristID, vorname, nachname, geburtsdatum FROM tourist;");
        return db.getCurrentQueryResult();
    }

    public void addTourist(String vorname, String nachname, String geburtsdatum) {
        db.executeStatement("INSERT INTO tourist (vorname, nachname, geburtsdatum) VALUES ('" +
            esc(vorname) + "', '" + esc(nachname) + "', '" + esc(geburtsdatum) + "');");
    }

    public void updateTourist(int id, String vorname, String nachname, String geburtsdatum) {
        db.executeStatement("UPDATE tourist SET vorname='" + esc(vorname) +
            "', nachname='" + esc(nachname) + "', geburtsdatum='" + esc(geburtsdatum) +
            "' WHERE touristID=" + id + ";");
    }

    public void deleteTourist(int id) {
        db.executeStatement("DELETE FROM tourist WHERE touristID=" + id + ";");
    }

    // ==================== LAND + SPRACHFILTER ====================
    public QueryResult getLaender(String spracheFilter) {
        if (spracheFilter == null || spracheFilter.trim().isEmpty()) {
            db.executeStatement("SELECT landID, name, kontinent, sprache FROM land;");
        } else {
            db.executeStatement("SELECT landID, name, kontinent, sprache FROM land WHERE LOWER(sprache) LIKE LOWER('%" +
                esc(spracheFilter.trim()) + "%');");
        }
        return db.getCurrentQueryResult();
    }

    public void addLand(String name, String kontinent, String sprache) {
        db.executeStatement("INSERT INTO land (name, kontinent, sprache) VALUES ('" +
            esc(name) + "', '" + esc(kontinent) + "', '" + esc(sprache) + "');");
    }

    public void updateLand(int id, String name, String kontinent, String sprache) {
        db.executeStatement("UPDATE land SET name='" + esc(name) +
            "', kontinent='" + esc(kontinent) + "', sprache='" + esc(sprache) +
            "' WHERE landID=" + id + ";");
    }

    public void deleteLand(int id) {
        db.executeStatement("DELETE FROM land WHERE landID=" + id + ";");
    }

    // ==================== SEHENSWUERDIGKEIT + SUCHE ====================
    public QueryResult getSehenswuerdigkeiten(String suche) {
        if (suche == null || suche.trim().isEmpty()) {
            db.executeStatement("SELECT sehenswuerdigkeitID, name, stadt, eintrittspreis, landID FROM sehenswuerdigkeit;");
        } else {
            String s = esc(suche.trim());
            db.executeStatement("SELECT sehenswuerdigkeitID, name, stadt, eintrittspreis, landID FROM sehenswuerdigkeit " +
                "WHERE LOWER(name) LIKE LOWER('%" + s + "%') OR LOWER(stadt) LIKE LOWER('%" + s + "%');");
        }
        return db.getCurrentQueryResult();
    }

    public void addSehenswuerdigkeit(String name, String stadt, String eintrittspreis, int landID) {
        db.executeStatement("INSERT INTO sehenswuerdigkeit (name, stadt, eintrittspreis, landID) VALUES ('" +
            esc(name) + "', '" + esc(stadt) + "', '" + esc(eintrittspreis) + "', " + landID + ");");
    }

    public void updateSehenswuerdigkeit(int id, String name, String stadt, String eintrittspreis, int landID) {
        db.executeStatement("UPDATE sehenswuerdigkeit SET name='" + esc(name) +
            "', stadt='" + esc(stadt) + "', eintrittspreis='" + esc(eintrittspreis) +
            "', landID=" + landID + " WHERE sehenswuerdigkeitID=" + id + ";");
    }

    public void deleteSehenswuerdigkeit(int id) {
        db.executeStatement("DELETE FROM sehenswuerdigkeit WHERE sehenswuerdigkeitID=" + id + ";");
    }

    // ==================== BEWERTUNG ====================
    public QueryResult getBewertungen() {
        db.executeStatement(
            "SELECT b.bewertungID, b.touristID, t.vorname || ' ' || t.nachname AS Tourist, " +
            "b.sehenswuerdigkeitID, s.name AS Sehenswuerdigkeit, b.sterne, b.kommentar " +
            "FROM bewertung b " +
            "JOIN tourist t ON b.touristID = t.touristID " +
            "JOIN sehenswuerdigkeit s ON b.sehenswuerdigkeitID = s.sehenswuerdigkeitID;"
        );
        return db.getCurrentQueryResult();
    }

    public void addBewertung(int sterne, String kommentar, int touristID, int sehenswuerdigkeitID) {
        db.executeStatement("INSERT INTO bewertung (sterne, kommentar, touristID, sehenswuerdigkeitID) VALUES (" +
            sterne + ", '" + esc(kommentar) + "', " + touristID + ", " + sehenswuerdigkeitID + ");");
    }

    public void updateBewertung(int id, int sterne, String kommentar) {
        db.executeStatement("UPDATE bewertung SET sterne=" + sterne +
            ", kommentar='" + esc(kommentar) + "' WHERE bewertungID=" + id + ";");
    }

    public void deleteBewertung(int id) {
        db.executeStatement("DELETE FROM bewertung WHERE bewertungID=" + id + ";");
    }

    // ==================== AUSWERTUNG (JOIN + GROUP BY) ====================
    public QueryResult getAuswertung() {
        db.executeStatement(
            "SELECT s.name AS Sehenswuerdigkeit, s.stadt AS Stadt, l.name AS Land, " +
            "ROUND(AVG(b.sterne), 2) AS Durchschnitt, COUNT(b.bewertungID) AS Anzahl " +
            "FROM sehenswuerdigkeit s " +
            "JOIN land l ON s.landID = l.landID " +
            "JOIN bewertung b ON s.sehenswuerdigkeitID = b.sehenswuerdigkeitID " +
            "GROUP BY s.sehenswuerdigkeitID " +
            "ORDER BY Durchschnitt DESC;"
        );
        return db.getCurrentQueryResult();
    }
}
