# TP Java 3D : DataFlight 

 - Application JavaFX qui affiche la Terre en 3D, trouve l'aéroport le plus proche d'un clic droit et
 - (pas encore fait → ) affiche les vols en direction de cet aéroport via l'API aviationstack .
---

## Etat d'Avancement

### Ce qui a été fait
- **`Aeroport`** : nom, pays, code IATA, latitude/longitude, `toString()`, `calculDistance()`.
- **`World`** : lecture du CSV (aéroports de type `large_airport` uniquement, 616 aéroports), `findNearestAirport(longitude, latitude)`, `findByCode(code)`, `distance(...)`. Testé : le point le plus proche de Paris c'est bien Orly (ORY).
- **`Earth`** (hérite de `Group`) : sphère de rayon 300 avec texture de la Terre, rotation sur l'axe Y (1 tour en 15 s), `createSphere(Aeroport, Color)` et `displayRedSphere(Aeroport)`.
- **`Interface`** (hérite de `Application`) : fenêtre JavaFX, caméra en perspective, zoom (clic maintenu + déplacement vertical), clic droit sur le globe : affiche latitude, longitude et aéroport le plus proche, puis pose une boule rouge dessus.
- **`flight`** : un vol défini par sa compagnie (code + nom), son numéro, ses aéroports de départ et d'arrivée (`Aeroport`) et ses horaires (`LocalDateTime`), `getDeparture()`, `getArrival()`, `toString()`.
- **`JsonFlightFiller`** : lecture du JSON de l'API aviationstack avec la bibliothèque `javax.json`, création d'un `Flight` par vol (les vols dont un aéroport n'est pas un `large_airport` sont ignorés), `getList()`, `displayFlight()`. Testé avec `test.txt` (vols vers Orly).

Parties 1 et 2 finies, et la partie 3 en cours (lecture du JSON OK).

### À faire
- Boules jaunes sur les aéroports de départ (`displayYellowSphere` dans `Earth`)
- Requêtes HTTP vers l'API aviationstack au clic droit, à la place de `test.txt` puis affichage des vols dispo
---

##  Pour lancer le projet

1. Java 25 (11 minimum), JavaFX SDK téléchargé (dossier `lib`).
2. Les fichiers de données sont dans `src/data/` (CSV des aéroports et image de la Terre).


 
## VM et JavaFx (Oracle)

1. **Bibliothèque JavaFX** : *Project Structure → Libraries → lib*. Retirer l'ancien chemin et ajoute le dossier `lib` du SDK javaFX.  

2. **Configuration d'exécution** :
   - Main class : `Classes.Interface`
   - *Modify options → Add VM options* coller les options selon windows ou macOS
   - Working directory : `$PROJECT_DIR$`. Les fichiers `src/data/...` sont chargés en chemin relatif.

 
## Si macOS
 
**Téléchargement** : SDK JavaFX 27.0.1.1 pour **macOS** via Oracle
 
Les bibliothèques natives (`.dylib`) sont directement dans `lib/`.
 
**VM options** :
```
--module-path "/Library/Logiciel/javafx-sdk-27.0.1.1/lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
```
 
---
 
## Si Windows
 
**Téléchargement** : SDK JavaFX 27.0.1.1 pour **Windows x64**, sur site d'**Oracle**.
Dézipper dans `C:\javafx-sdk-27.0.1.1`.
 
**Vérification** : il faut un dossier `bin\` qui contient `glass.dll`, `prism_d3d.dll`, `prism_sw.dll`…
 
**VM options** :
```
--module-path "C:\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics 
```
---

## Notes d'information en plus que j'ai trouvé utile

- **Clic droit** : `pane.setPickOnBounds(false)` est indispensable, sinon le `Pane` capte le clic à la place de la sphère et les coordonnées de texture sont `null`.
- **Placement des boules** : la latitude est convertie avec `Math.asin(latitude / 90.0)` avant le calcul des coordonnées 3D (parce que la sphère JavaFX elle était décalée à la verticale en hauteur par rapport à l'emplacement du clic réel).
- C'est la « correction empirique » du sujet.
- **Encodage** : certains noms d'aéroports du CSV s'affichent mal (`MÃ©rignac`). Cela vient du fichier, pas du code.
