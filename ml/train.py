"""Train and evaluate the bilingual SpamGuard SMS classifier."""

import csv
import json
from datetime import datetime
from pathlib import Path

import joblib
import pandas as pd
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import (
    accuracy_score,
    classification_report,
    confusion_matrix,
    f1_score,
    precision_score,
    recall_score,
)
from sklearn.model_selection import train_test_split
from sklearn.naive_bayes import MultinomialNB
from sklearn.pipeline import FeatureUnion, Pipeline


ROOT = Path(__file__).resolve().parent
DATA_DIR = ROOT / "data"
ENGLISH_DATA_FILE = DATA_DIR / "SMSSpamCollection"
FRENCH_DATA_FILE = DATA_DIR / "french_sms.csv"
MODEL_DIR = ROOT / "modele"
LABELS = ("ham", "spam")
LANGUAGES = ("en", "fr")
MAX_TEXT_LENGTH = 1000
FRENCH_MESSAGES_PER_TEMPLATE = 20


def _clean_frame(frame: pd.DataFrame, source: str) -> pd.DataFrame:
    required = {"label", "texte", "langue"}
    if not required.issubset(frame.columns):
        raise ValueError(f"Colonnes manquantes dans {source} : {sorted(required - set(frame.columns))}")

    cleaned = frame.copy()
    cleaned["label"] = cleaned["label"].astype("string").str.strip().str.lower()
    cleaned["texte"] = cleaned["texte"].astype("string").str.strip()
    valid = (
        cleaned["label"].isin(LABELS)
        & cleaned["texte"].notna()
        & cleaned["texte"].ne("")
        & cleaned["texte"].str.len().le(MAX_TEXT_LENGTH)
    )
    removed = int((~valid).sum())
    columns = ["label", "texte", "langue"]
    if "_groupe" in cleaned.columns:
        columns.append("_groupe")
    cleaned = cleaned.loc[valid, columns].copy()
    cleaned["_duplicate_key"] = cleaned["texte"].str.lower()
    duplicate_mask = cleaned.duplicated("_duplicate_key", keep="first")
    removed_duplicates = int(duplicate_mask.sum())
    cleaned = cleaned.loc[~duplicate_mask].drop(columns="_duplicate_key")
    if removed or removed_duplicates:
        print(
            f"{source}: {removed} ligne(s) invalide(s) et "
            f"{removed_duplicates} doublon(s) supprimé(s)"
        )
    return cleaned.reset_index(drop=True)


def load_dataset() -> pd.DataFrame:
    if not ENGLISH_DATA_FILE.is_file():
        raise FileNotFoundError(
            f"Dataset anglais introuvable : {ENGLISH_DATA_FILE}. "
            "Placez-y le fichier UCI SMSSpamCollection."
        )
    if not FRENCH_DATA_FILE.is_file():
        raise FileNotFoundError(
            f"Dataset français introuvable : {FRENCH_DATA_FILE}. "
            "Exécutez d'abord python ml/data/generate_french_sms.py."
        )

    english = pd.read_csv(
        ENGLISH_DATA_FILE,
        sep="\t",
        header=None,
        names=["label", "texte"],
        quoting=csv.QUOTE_NONE,
        encoding="utf-8",
        dtype="string",
    )
    english["langue"] = "en"
    english["_groupe"] = [f"en-{index}" for index in range(len(english))]
    french = pd.read_csv(
        FRENCH_DATA_FILE,
        sep=";",
        quoting=csv.QUOTE_MINIMAL,
        encoding="utf-8",
        dtype="string",
    )
    french["langue"] = "fr"
    french["_groupe"] = [
        f"fr-{index // FRENCH_MESSAGES_PER_TEMPLATE}"
        for index in range(len(french))
    ]

    frame = pd.concat([english, french], ignore_index=True)
    if frame.empty:
        raise ValueError("Les datasets anglais et français sont vides.")
    frame = _clean_frame(frame, "Datasets")

    counts = frame.groupby(["langue", "label"]).size().unstack(fill_value=0)
    for language in LANGUAGES:
        language_counts = counts.loc[language] if language in counts.index else pd.Series(dtype=int)
        if any(language_counts.get(label, 0) < 2 for label in LABELS):
            raise ValueError(
                f"Il faut au moins deux exemples ham et spam en {language} après nettoyage."
            )
        ham_count = int(language_counts.get("ham", 0))
        spam_count = int(language_counts.get("spam", 0))
        ratio = ham_count / spam_count
        balance = "équilibré" if 0.8 <= ratio <= 1.25 else "déséquilibré"
        print(
            f"{language}: ham={ham_count}, spam={spam_count}, "
            f"ratio ham/spam={ratio:.2f} ({balance})"
        )
    return frame


def _split_indices(frame: pd.DataFrame) -> tuple[pd.Index, pd.Index]:
    groups = frame.groupby("_groupe", sort=False).agg(
        langue=("langue", "first"),
        label=("label", "first"),
    )
    _, test_groups = train_test_split(
        groups.index,
        test_size=0.2,
        random_state=42,
        stratify=groups["langue"] + "_" + groups["label"],
    )
    is_test = frame["_groupe"].isin(test_groups)
    return frame.index[~is_test], frame.index[is_test]


def _features() -> FeatureUnion:
    return FeatureUnion(
        [
            (
                "mots",
                TfidfVectorizer(
                    lowercase=True,
                    ngram_range=(1, 2),
                    min_df=2,
                ),
            ),
            (
                "caracteres",
                TfidfVectorizer(
                    analyzer="char_wb",
                    lowercase=True,
                    ngram_range=(2, 5),
                    min_df=1,
                ),
            ),
        ]
    )


def build_candidates() -> dict[str, Pipeline]:
    return {
        "Naive Bayes": Pipeline(
            [
                ("tfidf", _features()),
                ("clf", MultinomialNB(alpha=0.1)),
            ]
        ),
        "Régression logistique": Pipeline(
            [
                ("tfidf", _features()),
                (
                    "clf",
                    LogisticRegression(max_iter=1000, class_weight="balanced"),
                ),
            ]
        ),
    }


def _metrics(y_true: pd.Series, predictions: object) -> dict[str, float]:
    return {
        "exactitude": round(float(accuracy_score(y_true, predictions)), 4),
        "precision_spam": round(
            float(precision_score(y_true, predictions, pos_label="spam", zero_division=0)), 4
        ),
        "rappel_spam": round(
            float(recall_score(y_true, predictions, pos_label="spam", zero_division=0)), 4
        ),
        "f1_spam": round(
            float(f1_score(y_true, predictions, pos_label="spam", zero_division=0)), 4
        ),
    }


def train() -> dict[str, object]:
    frame = load_dataset()
    print(f"\n{len(frame)} messages chargés")
    print(frame.groupby(["langue", "label"]).size().to_string())

    train_indices, test_indices = _split_indices(frame)
    train_frame = frame.loc[train_indices]
    test_frame = frame.loc[test_indices]
    x_train = train_frame["texte"]
    y_train = train_frame["label"]
    x_test = test_frame["texte"]
    y_test = test_frame["label"]

    results: dict[str, tuple[Pipeline, object, float]] = {}
    for name, candidate in build_candidates().items():
        candidate.fit(x_train, y_train)
        predictions = candidate.predict(x_test)
        spam_f1 = f1_score(y_test, predictions, pos_label="spam", zero_division=0)
        results[name] = (candidate, predictions, float(spam_f1))

        print(f"\n===== {name} =====")
        print(classification_report(y_test, predictions, labels=list(LABELS), digits=3))
        print("Matrice de confusion (lignes = réalité, colonnes = prédiction) [ham, spam] :")
        print(confusion_matrix(y_test, predictions, labels=list(LABELS)))

    best_name = max(results, key=lambda name: results[name][2])
    best_model, predictions, _ = results[best_name]
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    joblib.dump(best_model, MODEL_DIR / "spam_model.joblib")

    predictions_by_index = pd.Series(predictions, index=test_frame.index)
    global_metrics = _metrics(y_test, predictions)
    per_language: dict[str, dict[str, float]] = {}
    confusion_by_language: dict[str, list[list[int]]] = {}
    for language in LANGUAGES:
        language_mask = test_frame["langue"].eq(language)
        language_truth = y_test.loc[language_mask]
        language_predictions = predictions_by_index.loc[language_mask]
        per_language[language] = _metrics(language_truth, language_predictions)
        confusion_by_language[language] = confusion_matrix(
            language_truth,
            language_predictions,
            labels=list(LABELS),
        ).tolist()

    metrics: dict[str, object] = {
        "algorithme": best_name,
        **global_metrics,
        "nb_entrainement": len(train_frame),
        "nb_test": len(test_frame),
        "date_entrainement": datetime.now().strftime("%Y-%m-%d %H:%M"),
        "langues": list(LANGUAGES),
        "par_langue": per_language,
        "matrice_confusion": {
            "ordre_labels": list(LABELS),
            "globale": confusion_matrix(y_test, predictions, labels=list(LABELS)).tolist(),
            "par_langue": confusion_by_language,
        },
    }
    (MODEL_DIR / "metrics.json").write_text(
        json.dumps(metrics, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )

    print(f"\n>>> Modèle retenu : {best_name}")
    print(json.dumps(metrics, ensure_ascii=False, indent=2))

    french_test = test_frame["langue"].eq("fr")
    misclassified = test_frame.loc[french_test].copy()
    misclassified["prediction"] = predictions_by_index.loc[misclassified.index]
    misclassified = misclassified.loc[misclassified["label"] != misclassified["prediction"]]
    print("\nExemples français mal classés (jeu de test) :")
    if misclassified.empty:
        print("Aucun")
    else:
        for row in misclassified.head(10).itertuples(index=False):
            print(f"réel={row.label}, prédit={row.prediction} : {row.texte}")

    spam_index = list(best_model.classes_).index("spam")
    examples = [
        ("fr", "Votre colis est bloqué, payez 2 € ici pour le recevoir."),
        ("fr", "On se retrouve à 18h devant la fac ?"),
        ("en", "WINNER!! You have won a 1000 cash prize. Call now to claim."),
        ("en", "Hey, are we still meeting at the library at 5pm?"),
    ]
    print("\nP(spam)  Langue  Message")
    for language, text in examples:
        probability = best_model.predict_proba([text])[0][spam_index]
        print(f"{probability:6.1%}  {language:>6}  {text}")
    return metrics


if __name__ == "__main__":
    train()
