"""Train and evaluate the SpamGuard SMS classifier."""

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
from sklearn.pipeline import Pipeline


ROOT = Path(__file__).resolve().parent
DATA_FILE = ROOT / "data" / "SMSSpamCollection"
MODEL_DIR = ROOT / "modele"
LABELS = ("ham", "spam")


def load_dataset() -> pd.DataFrame:
    if not DATA_FILE.is_file():
        raise FileNotFoundError(
            f"Dataset introuvable : {DATA_FILE}. "
            "Placez le fichier UCI SMSSpamCollection dans ml/data/."
        )

    frame = pd.read_csv(
        DATA_FILE,
        sep="\t",
        header=None,
        names=["label", "texte"],
        quoting=csv.QUOTE_NONE,
        encoding="utf-8",
    )
    if frame.empty:
        raise ValueError(f"Le dataset est vide : {DATA_FILE}")
    if frame.isnull().any().any():
        raise ValueError("Le dataset contient des étiquettes ou des messages vides.")

    labels = set(frame["label"].unique())
    if labels != set(LABELS):
        raise ValueError(f"Étiquettes inattendues : {sorted(labels)} (attendu : ham, spam).")
    if frame["label"].value_counts().min() < 2:
        raise ValueError("Il faut au moins deux exemples de chaque classe pour la séparation.")
    return frame


def build_candidates() -> dict[str, Pipeline]:
    return {
        "Naive Bayes": Pipeline(
            [
                ("tfidf", TfidfVectorizer(lowercase=True, ngram_range=(1, 2), min_df=2)),
                ("clf", MultinomialNB(alpha=0.1)),
            ]
        ),
        "Régression logistique": Pipeline(
            [
                ("tfidf", TfidfVectorizer(lowercase=True, ngram_range=(1, 2), min_df=2)),
                (
                    "clf",
                    LogisticRegression(max_iter=1000, class_weight="balanced"),
                ),
            ]
        ),
    }


def train() -> dict[str, object]:
    frame = load_dataset()
    print(f"{len(frame)} messages chargés")
    print(frame["label"].value_counts(normalize=True).round(3))
    print(frame.sample(min(5, len(frame)), random_state=1).to_string(index=False))

    x_train, x_test, y_train, y_test = train_test_split(
        frame["texte"],
        frame["label"],
        test_size=0.2,
        random_state=42,
        stratify=frame["label"],
    )

    results: dict[str, tuple[Pipeline, object, float]] = {}
    for name, candidate in build_candidates().items():
        candidate.fit(x_train, y_train)
        predictions = candidate.predict(x_test)
        spam_f1 = f1_score(y_test, predictions, pos_label="spam")
        results[name] = (candidate, predictions, spam_f1)

        print(f"\n===== {name} =====")
        print(classification_report(y_test, predictions, labels=list(LABELS), digits=3))
        print("Matrice de confusion (lignes = réalité, colonnes = prédiction) [ham, spam] :")
        print(confusion_matrix(y_test, predictions, labels=list(LABELS)))

    best_name = max(results, key=lambda name: results[name][2])
    best_model, predictions, _ = results[best_name]
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    joblib.dump(best_model, MODEL_DIR / "spam_model.joblib")

    metrics: dict[str, object] = {
        "algorithme": best_name,
        "exactitude": round(float(accuracy_score(y_test, predictions)), 4),
        "precision_spam": round(
            float(precision_score(y_test, predictions, pos_label="spam")), 4
        ),
        "rappel_spam": round(float(recall_score(y_test, predictions, pos_label="spam")), 4),
        "f1_spam": round(float(f1_score(y_test, predictions, pos_label="spam")), 4),
        "nb_entrainement": len(x_train),
        "nb_test": len(x_test),
        "date_entrainement": datetime.now().strftime("%Y-%m-%d %H:%M"),
    }
    (MODEL_DIR / "metrics.json").write_text(
        json.dumps(metrics, ensure_ascii=False, indent=2),
        encoding="utf-8",
    )
    print(f"\n>>> Modèle retenu : {best_name}")
    print(json.dumps(metrics, ensure_ascii=False, indent=2))

    spam_index = list(best_model.classes_).index("spam")
    examples = [
        "WINNER!! You have won a 1000 cash prize. Call 09061701461 now to claim.",
        "Hey, are we still meeting at the library at 5pm?",
        "URGENT: your account is blocked. Send your PIN to unlock it.",
        "Can you buy some bread on your way home please",
    ]
    print("\nP(spam)  Message")
    for text in examples:
        probability = best_model.predict_proba([text])[0][spam_index]
        print(f"{probability:6.1%}  {text}")
    return metrics


if __name__ == "__main__":
    train()
