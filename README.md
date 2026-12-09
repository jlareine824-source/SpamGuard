# SpamGuard

Projet de détection de SMS frauduleux réalisé par NGOBOGO JULIE (ITT3IR) et MESSI ATANGANA (ITT3RC).

L’application Android est située dans `android/` et utilise le package `com.supptic.spamguard`. Le modèle scikit-learn est entraîné dans `ml/train.py` et l’API est développée avec FastAPI dans `api/main.py`.

## Données

Le dossier `ml/data/` contient les données anglaises UCI, les données françaises synthétiques et le script de génération. Les détails sont disponibles dans [`ml/data/README.md`](ml/data/README.md).

Les données françaises sont synthétiques. Elles peuvent servir à tester le modèle et l’application, mais pas à mesurer sérieusement ses performances sur de vrais SMS français.

## Installation

Sous Windows PowerShell :

```powershell
python -m venv .venv
.\.venv\Scripts\Activate.ps1
pip install -r requirements.txt
python ml/train.py
```

Le script compare une régression logistique et un Naive Bayes avec TF-IDF sur les mots et les caractères. Le modèle choisi est enregistré dans `ml/modele/` avec les métriques dans `ml/modele/metrics.json`.

Pour recréer le jeu français :

```powershell
python ml/data/generate_french_sms.py
```

## Résultats obtenus

Évaluation du 4 décembre 2026 :

| Modèle | Exactitude | Précision spam | Rappel spam | F1 spam |
|---|---:|---:|---:|---:|
| Naive Bayes | 0,9888 | 0,9900 | 0,9466 | 0,9679 |
| Régression logistique | 0,9908 | 0,9805 | 0,9663 | 0,9734 |

| Jeu de test | Exactitude | Précision spam | Rappel spam | F1 spam | Exemples |
|---|---:|---:|---:|---:|---:|
| Global | 0,9908 | 0,9805 | 0,9663 | 0,9734 | 1 192 |
| Français synthétique | 1,0000 | 1,0000 | 1,0000 | 1,0000 | 160 |
| Anglais UCI | 0,9893 | 0,9680 | 0,9453 | 0,9565 | 1 032 |

## Lancer l’API

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Documentation : <http://localhost:8000/docs>

| Méthode | Route | Résultat |
|---|---|---|
| GET | `/api/sante` | État de l’API |
| GET | `/api/modele` | Métriques enregistrées |
| POST | `/api/analyser` | Analyse d’un texte JSON contenant 1 à 1 000 caractères |

## Application Android

Les sources se trouvent dans `android/app/src/main/`. `SpamGuardApiService` décrit les appels HTTP, `AnalysisResponse` représente la réponse du serveur, et `SpamGuardRepository` relaye les données vers `AnalyseViewModel` et les écrans.

L’adresse du serveur est définie dans `BuildConfig.API_BASE_URL` avec `RetrofitClient`.

### Historique

L’historique est gardé en mémoire pendant l’ouverture de l’application. Une fermeture complète du processus Android efface les analyses. Pour rendre l’historique permanent, il faudrait utiliser une base Room avec SQLite.

### Pourquoi `10.0.2.2` fonctionne dans l’émulateur

L’émulateur Android utilise `10.0.2.2` pour joindre le PC hôte. Ce numéro ne représente pas l’adresse du PC depuis un vrai téléphone. Sur un appareil physique, il faut utiliser l’adresse réseau du serveur ou utiliser l’URL HTTPS déjà hébergée.

### Erreurs HTTP

Avec Retrofit :

- `onResponse` est appelé pour les réponses HTTP, même pour les erreurs 404 ou 422.
- `onFailure` est appelé lorsqu’il n’y a pas de réponse HTTP, notamment après une coupure réseau ou une erreur DNS.
- `network_security_config.xml` n’est plus nécessaire pour l’URL hébergée parce qu’elle utilise HTTPS.

## Questions de cours

1. Un classificateur qui prédit toujours `ham` peut avoir une exactitude élevée si les SMS légitimes sont majoritaires. Son rappel `spam` reste nul, donc l’exactitude seule masque ses erreurs sur les arnaques.
2. Pour un filtre anti-arnaque, le rappel `spam` est prioritaire parce qu’un faux négatif laisse passer une fraude. La précision reste nécessaire pour limiter les blocages des SMS légitimes.

## GitHub

```powershell
git add android
git diff --cached --check
git commit -m "feat(android): écran historique des analyses"
git push -u origin feature/android-historique
```
