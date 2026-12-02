# MEMBRE DU GROUPE
NGOBOGO JULIE ITT3IR
MESSI ATANGANA ITT3RC
# SpamGuard

Détection de SMS frauduleux avec un pipeline scikit-learn exposé par FastAPI.
L’application Android utilise le package `com.supptic.spamguard`.

## Utilisateur A — Partie serveur

Le dataset UCI `SMSSpamCollection` est versionné dans `ml/data/`. Sa source et sa
licence CC BY 4.0 sont indiquées dans [`ml/data/README.md`](ml/data/README.md).

### Installer et entraîner

Sous Windows PowerShell :

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python ml/train.py
```

Le script sépare les données en entraînement/test de façon stratifiée, compare
Naive Bayes et la régression logistique avec TF-IDF, puis sauvegarde le meilleur
pipeline et ses métriques dans `ml/modele/`.

Dernière évaluation sur le jeu de test (1 115 SMS) :

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes (retenu) | 0,9874 | 0,9927 | 0,9128 | 0,9510 |
| Régression logistique | 0,9829 | 0,9392 | 0,9329 | 0,9360 |

Ces résultats sont ceux de l’exécution du 02/12/2026 ; `metrics.json` est
regénéré par chaque entraînement.

### Lancer l’API

Après l’entraînement :

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Documentation interactive : <http://localhost:8000/docs>

Routes disponibles :

| Méthode | URL | Résultat |
|---|---|---|
| GET | `/api/sante` | `{"statut":"ok"}` |
| GET | `/api/modele` | Métriques enregistrées |
| POST | `/api/analyser` | Verdict pour `{"texte":"..."}` (1 à 1 000 caractères) |

### Limites connues

Le corpus d’entraînement est en anglais ; les SMS frauduleux en français peuvent
être mal classés. L’historique Android est conservé en mémoire pendant la session
et disparaît à la fermeture complète de l’application.

## Utilisateur A — Écran Historique

Les sources Java et ressources de l’écran se trouvent sous
`android/app/src/main/`. Elles utilisent les contrats de `Analyse`,
`ReponseAnalyse` et `AnalyseViewModel` décrits dans le TP Partie 2. Le projet
Android Studio initial et les couches réseau/référentiel de l’étudiant B ne
figuraient pas dans le dépôt au démarrage ; créer le projet `Empty Views
Activity` demandé par le TP puis intégrer ces sources après la fusion de
`feature/android-network`. Pour brancher l’écran :

1. Ajouter une entrée `action_historique` dans `res/menu/menu_main.xml` et
   ouvrir `HistoriqueActivity` avec un `Intent` dans le listener de la barre
   d’outils.
2. Déclarer `.ui.HistoriqueActivity` dans `AndroidManifest.xml` avec
   `android:exported="false"` et
   `android:parentActivityName=".ui.MainActivity"`.
3. Ajouter les dépendances AppCompat, Material Components, Lifecycle et
   RecyclerView du TP Partie 2.

## Questions de cours

1. Un classifieur qui répond toujours `ham` atteint l’exactitude correspondant à
   la proportion de messages `ham` (environ 87 % dans ce corpus), mais son rappel
   de la classe `spam` est nul. L’exactitude masque donc l’échec sur la classe
   minoritaire.
2. Pour un filtre anti-arnaque, un faux négatif laisse passer une arnaque ; le
   rappel `spam` est donc à surveiller en priorité, tout en suivant la précision
   pour éviter de bloquer trop de messages légitimes.

## GitHub

Après avoir configuré un dépôt GitHub vide comme `origin`, suivre le flux du TP :

```powershell
git add .
git commit -m "chore: structure du projet et dataset SMS Spam Collection"
git branch -M main
git push -u origin main
git checkout -b develop
git push -u origin develop
git checkout -b feature/ml-training
```

Après validation du modèle, ouvrir une Pull Request
`feature/ml-training` → `develop`. Faire ensuite de même avec
`feature/api`, puis `feature/android-historique` après la fusion des couches
Android de l’étudiant B. Les branches et Pull Requests doivent être créées sur
le dépôt GitHub du binôme ; aucun dépôt distant n’était configuré dans ce
dossier au moment de la préparation.
