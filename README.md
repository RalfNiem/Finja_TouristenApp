# Tourismus-Bewertungssystem

Dieses Schulprojekt ist eine Java-Anwendung mit grafischer Oberfläche. Damit lassen sich Touristen, Länder, Sehenswürdigkeiten und Bewertungen verwalten.

Die Daten werden in einer lokalen SQLite-Datenbank gespeichert. Beim ersten Start erzeugt das Programm die benötigten Tabellen und fügt Beispieldaten ein.

## Funktionen

- Touristen anlegen, ändern und löschen
- Länder anlegen, ändern und löschen
- Sehenswürdigkeiten anlegen, ändern und löschen
- Sehenswürdigkeiten nach Name oder Stadt suchen
- Länder nach Sprache filtern
- Bewertungen mit Sternen und Kommentaren verwalten
- Durchschnittliche Bewertungen und Anzahl der Bewertungen auswerten

## Voraussetzungen

- Java Development Kit (JDK)
- Visual Studio Code
- Die VS-Code-Erweiterung „Extension Pack for Java“

Der benötigte SQLite-JDBC-Treiber befindet sich bereits im Ordner `lib`.

## Projekt starten

1. Öffne den Projektordner in Visual Studio Code.
2. Öffne die Datei `src/Hauptfenster.java`.
3. Klicke auf den Startknopf neben der Methode `main`.

Alternativ kann das Programm im PowerShell-Fenster aus dem Projektordner mit diesen Befehlen gestartet werden:

```powershell
javac -encoding UTF-8 -cp "lib\*" -d bin src\*.java
java -cp "bin;lib\*" Hauptfenster
```

## Projektstruktur

```text
src/        Java-Quellcode
lib/        SQLite-JDBC-Treiber
bin/        Erzeugte Klassendateien (nicht bei GitHub gespeichert)
tourismus.db SQLite-Datenbank
```

## Datenbank

Die Anwendung verwendet vier Tabellen:

- `tourist`
- `land`
- `sehenswuerdigkeit`
- `bewertung`

Die Tabellen sind über Fremdschlüssel miteinander verbunden. Wenn zum Beispiel ein Land gelöscht wird, werden die dazugehörigen Sehenswürdigkeiten ebenfalls gelöscht.

## Hinweis

`tourismus.db` enthält die lokale Datenbank. Änderungen, die über die Anwendung vorgenommen werden, werden direkt in dieser Datei gespeichert.
