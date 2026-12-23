# DataFlight : TP Java 3D / UML

Application JavaFX qui affiche la Terre en 3D. Un clic droit sur le globe trouve l'aéroport le plus proche, récupère les vols qui y arrivent via l'API [aviationstack](https://aviationstack.com/documentation), puis trace leurs trajets depuis les aéroports de départ.

Projet réalisé en binôme (NTSO – YMOU) à l'ENSEA, dans le cadre du TP Java/UML du semestre 9.

## Sommaire

- [Fonctionnalités](#fonctionnalités)
- [Commandes](#commandes)
- [Prérequis](#prérequis)
- [Installation](#installation)
- [Lancer le projet](#lancer-le-projet)
- [Tester sans interface ni clé API](#tester-sans-interface-ni-clé-api)
- [Structure du projet](#structure-du-projet)
- [Architecture](#architecture)
- [Choix techniques](#choix-techniques)
- [Dépannage](#dépannage)
- [Limites connues](#limites-connues)
- [État d'avancement](#état-davancement)
- [Auteurs](#auteurs)

## Fonctionnalités

- **Globe 3D** texturé, en rotation continue (1 tour en 60 s).
- **Zoom** au clavier ou à la souris.
- **Recherche de l'aéroport le plus proche** du point cliqué, parmi 616 grands aéroports.
- **Vols en arrivée** récupérés par requête HTTP, sans bloquer l'interface.
- **Affichage des trajets** : boule rouge sur l'aéroport d'arrivée, boules jaunes sur les aéroports de départ, traits orange animés entre les deux.
- **Détail des vols dans la console**, regroupés par aéroport de départ.
- **Cache en mémoire** : un aéroport déjà chargé ne consomme pas de nouvelle requête API.

## Commandes

| Action | Effet |
|---|---|
| `Z` | Zoom avant |
| `S` | Zoom arrière |
| Clic maintenu + souris vers le haut | Zoom avant |
| Clic maintenu + souris vers le bas | Zoom arrière |
| Clic droit sur le globe | Sélectionne l'aéroport le plus proche et charge ses arrivées |

## Prérequis

| Élément | Version | Remarque |
|---|---|---|
| JDK | 25 ou plus | Exigé par JavaFX 27 et par la syntaxe `void main()` de `Main.java` |
| SDK JavaFX | 27.0.1.1 | À télécharger pour son système (Windows x64 ou macOS) sur le site d'Oracle |
| Bibliothèque JSON | `javax.json` | Par exemple [`org.glassfish:javax.json:1.1.4`](https://central.sonatype.com/artifact/org.glassfish/javax.json/1.1.4) (un seul `.jar`) |
| Clé API aviationstack | – | Gratuite sur [aviationstack.com](https://aviationstack.com), 100 requêtes par mois |
| IntelliJ IDEA | – | Le projet n'utilise ni Maven ni Gradle, les bibliothèques s'ajoutent à la main |

Sans clé API, le globe, le zoom et la recherche d'aéroport fonctionnent. Seuls les vols ne s'affichent pas.

## Installation

### 1. Cloner le dépôt

```bash
git clone https://github.com/Nordine9528/TP_Java-UML_NTSO-YMOU-S9.git
```

Ouvrir ensuite le dossier dans IntelliJ.

### 2. Installer le SDK JavaFX

- **Windows** : dézipper dans `C:\javafx-sdk-27.0.1.1`. Le dossier `bin\` doit contenir `glass.dll`, `prism_d3d.dll`, `prism_sw.dll`, etc.
- **macOS** : dézipper par exemple dans `/Library/Logiciel/javafx-sdk-27.0.1.1`. Les bibliothèques natives (`.dylib`) sont directement dans `lib/`.

### 3. Installer la bibliothèque JSON

Placer le `.jar` de `javax.json` dans un dossier dédié, par exemple `libJson`.

### 4. Déclarer les bibliothèques dans IntelliJ

Dans *File → Project Structure → Libraries → lib* :

1. retirer les anciens chemins, propres à une autre machine ;
2. ajouter le dossier `lib` du SDK JavaFX ;
3. ajouter le dossier `libJson`.

Vérifier aussi que *Project Structure → Project → SDK* pointe vers un JDK 25 ou plus.

### 5. Préparer la clé API

La clé est lue dans la variable d'environnement `AVIATIONSTACK_KEY`. Ne jamais l'écrire dans le code ni la committer.

## Lancer le projet

### Avec IntelliJ

Créer une configuration *Application* (*Run → Edit Configurations*) :

| Champ | Valeur |
|---|---|
| Main class | `Classes.Interface` |
| Working directory | `$PROJECT_DIR$` |
| Environment variables | `AVIATIONSTACK_KEY=votre_cle` |
| VM options | voir ci-dessous (*Modify options → Add VM options*) |

**Windows**

```
--module-path "C:\javafx-sdk-27.0.1.1\lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
```

**macOS**

```
--module-path "/Library/Logiciel/javafx-sdk-27.0.1.1/lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
```

Le répertoire de travail doit être la racine du projet, car les fichiers de `src/data/` sont chargés en chemin relatif.

### En ligne de commande

Depuis la racine du projet, en adaptant les chemins.

**macOS**

```bash
export AVIATIONSTACK_KEY="votre_cle"
FX="/Library/Logiciel/javafx-sdk-27.0.1.1/lib"
JSON="/chemin/vers/libJson/javax.json-1.1.4.jar"

javac -encoding UTF-8 --module-path "$FX" --add-modules javafx.controls -cp "$JSON" -d out src/Classes/*.java
java --module-path "$FX" --add-modules javafx.controls --enable-native-access=javafx.graphics -cp "out:$JSON" Classes.Interface
```

**Windows (PowerShell)**

```powershell
$env:AVIATIONSTACK_KEY = "votre_cle"
$FX = "C:\javafx-sdk-27.0.1.1\lib"
$JSON = "C:\chemin\vers\libJson\javax.json-1.1.4.jar"

javac -encoding UTF-8 --module-path $FX --add-modules javafx.controls -cp $JSON -d out (Get-ChildItem src\Classes\*.java).FullName
java --module-path $FX --add-modules javafx.controls --enable-native-access=javafx.graphics -cp "out;$JSON" Classes.Interface
```

### Exemple de sortie console

Après un clic droit près de Paris (extrait) :

```
----------------------------------------------------------------------
AEROPORT D'ARRIVEE : Paris-Orly Airport (ORY)
Pays : FR | Latitude : 48.7233333 | Longitude : 2.3794444
----------------------------------------------------------------------
AEROPORTS DE DEPART : 21 (63 vols)

LIS - Humberto Delgado Airport (Lisbon Portela Airport) (PT)
    TP434    TAP Air Portugal                 29/11 06:40 -> 29/11 10:10
```

## Tester sans interface ni clé API

Deux points d'entrée fonctionnent hors ligne.

**`Main`** vérifie la lecture du CSV et la recherche d'aéroport autour de Paris (2.316, 48.866) :

```
Found 616 airports.
Aeroport [IATA=ORY, name=Paris-Orly Airport, country=FR, lat=48.7233333, lon=2.3794444]
0.022100575956016263
Aeroport [IATA=CDG, name=Charles de Gaulle International Airport, country=FR, lat=49.012798, lon=2.55]
0.045174731214592256
```

Orly est bien plus proche que Charles-de-Gaulle.

**`Classes.JsonFlightFiller`** lit `src/data/JsonOrly.txt`, une vraie réponse de l'API (100 vols vers Orly, 29/11/2021), et affiche les 63 vols exploitables. Les 37 autres sont ignorés, car un de leurs aéroports n'est pas un `large_airport`.

## Structure du projet

```
.
├── README.md
├── TP_DataflightProject_NTSO-YMOU.iml     # module IntelliJ
├── .idea/                                 # configuration IntelliJ (JDK, bibliothèques)
└── src/
    ├── Main.java                          # test console de World
    ├── Classes/
    │   ├── Interface.java                 # fenêtre, caméra, souris, clavier (point d'entrée)
    │   ├── Earth.java                     # globe, rotation, boules et trajets
    │   ├── FlightArc.java                 # trait courbe animé entre deux points
    │   ├── World.java                     # lecture du CSV et recherche d'aéroports
    │   ├── Aeroport.java                  # un aéroport
    │   ├── flight.java                    # un vol
    │   ├── AviationStackClient.java       # requêtes HTTP vers l'API
    │   └── JsonFlightFiller.java          # conversion du JSON en liste de vols
    └── data/
        ├── airport-codes_no_comma.csv     # aéroports du monde entier (57 421 lignes)
        ├── Image_Terre.png                # texture du globe (5400 × 2700)
        └── JsonOrly.txt                   # exemple de réponse de l'API
```

### Déroulement d'un clic droit

1. `Interface` récupère les coordonnées de texture du point cliqué et les convertit en latitude et longitude.
2. `World.findNearestAirport()` renvoie l'aéroport le plus proche.
3. `Earth.displayRedSphere()` efface les trajets précédents et pose la boule rouge.
4. Sur le thread `api-aviationstack`, les vols sont lus dans le cache ou demandés à l'API.
5. `JsonFlightFiller` transforme le JSON en liste de `flight`.
6. Les vols s'affichent dans la console, puis `Earth.displayYellowBall()` est appelée sur le thread JavaFX pour tracer les boules jaunes et les trajets.

## Choix techniques

- **Distance entre aéroports** : la formule `(Δlat)² + (Δlon × cos(latitude moyenne))²` suffit pour comparer des distances. Le résultat est en degrés au carré, pas en kilomètres.
- **Position des boules** : la latitude est convertie avec `Math.asin(latitude / 90.0)`, car la sphère JavaFX décale verticalement la texture par rapport à l'emplacement réel. C'est la « correction empirique » du sujet.
- **Détection du clic** : `pane.setPickOnBounds(false)` est indispensable. Sinon le `Pane` capte le clic à la place de la sphère et les coordonnées de texture valent `null`. Les boules et les trajets laissent aussi passer le clic (`setMouseTransparent(true)`).
- **Thread séparé pour l'API** : la requête peut durer plusieurs secondes et figerait la fenêtre. Un seul thread traite les demandes dans l'ordre. Il est en mode *daemon* pour que le programme se ferme avec la fenêtre.
- **`Platform.runLater()`** : la scène JavaFX ne peut être modifiée que depuis son propre thread.
- **Trajets courbes** : chaque arc suit le chemin le plus court sur la sphère, découpé en 40 cylindres dévoilés en 2 secondes. Plus le vol est long, plus l'arc monte.
- **Délais réseau** : 10 s pour la connexion, 30 s pour la réponse.

## Dépannage

| Symptôme | Cause probable | Solution |
|---|---|---|
| `package javax.json does not exist` | Bibliothèque JSON absente | Ajouter le `.jar` à la bibliothèque `lib` du projet |
| `JavaFX runtime components are missing` | VM options absentes ou mauvais chemin | Vérifier `--module-path` et `--add-modules` |
| `UnsupportedClassVersionError` | JDK trop ancien | Utiliser un JDK 25 ou plus |
| `Image introuvable` ou `chemin invalide` | Mauvais répertoire de travail | Le régler sur `$PROJECT_DIR$` |
| `token manquant veuillez l'ajouter...` | Variable `AVIATIONSTACK_KEY` absente | L'ajouter à la configuration d'exécution |
| `Erreur HTTP:401` ou `403` | Clé invalide ou accès refusé | Vérifier la clé sur son compte aviationstack |
| `Erreur HTTP:429` | Quota ou fréquence de requêtes dépassés | Attendre, ou utiliser une autre formule |

## Limites connues

- Seuls les aéroports de type `large_airport` sont chargés. Les vols depuis ou vers un aéroport plus petit sont ignorés.
- L'API renvoie au maximum 100 vols par requête et l'application ne lit que la première page.
- Les vols en partage de code apparaissent plusieurs fois, une par compagnie.
- 10 des 616 aéroports n'ont pas de code IATA dans le CSV : la recherche de leurs vols part sans code et ne peut pas donner un résultat fiable.
- Le calcul de distance ne gère pas le passage de la longitude 180° à -180° : près de cette ligne, l'aéroport trouvé peut ne pas être le plus proche.
- Le zoom est borné au clavier, mais pas à la souris.
- Certains noms s'affichent mal (`MÃ©rignac`). Le défaut vient du fichier CSV, pas du code.
- Le cache est perdu à la fermeture de l'application.

## État d'avancement

- [x] **Partie 1** : lecture du CSV, classes `Aeroport` et `World`, recherche de l'aéroport le plus proche
- [x] **Partie 2** : globe 3D, rotation, zoom, clic droit et boule rouge
- [x] **Partie 3** : lecture du JSON, requêtes à l'API, boules jaunes et affichage des vols
- [x] **En plus** : trajets animés, cache des vols, affichage console groupé

## Auteurs

- **Nordine TSOULI** (NTSO)
- **Yeemen MOUBOUNGOULOU MANIONGUI** (YMOU)
