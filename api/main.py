"""FastAPI service for SpamGuard."""

import json
from contextlib import asynccontextmanager
from pathlib import Path
from typing import Annotated

import joblib
from fastapi import FastAPI, Request
from fastapi.exceptions import RequestValidationError
from fastapi.responses import JSONResponse
from pydantic import BaseModel, StringConstraints


MODEL_DIR = Path(__file__).resolve().parent.parent / "ml" / "modele"


@asynccontextmanager
async def lifespan(app: FastAPI):
    model_path = MODEL_DIR / "spam_model.joblib"
    metrics_path = MODEL_DIR / "metrics.json"
    if not model_path.is_file() or not metrics_path.is_file():
        raise FileNotFoundError(
            "Modèle ou métriques absents. Lancez d'abord : python ml/train.py"
        )

    app.state.modele = joblib.load(model_path)
    app.state.metriques = json.loads(metrics_path.read_text(encoding="utf-8"))
    app.state.index_spam = list(app.state.modele.classes_).index("spam")
    yield


app = FastAPI(
    title="SpamGuard API",
    version="1.0",
    description="Détection de SMS frauduleux (TP Sup'Ptic)",
    lifespan=lifespan,
)


class RequeteAnalyse(BaseModel):
    texte: Annotated[
        str,
        StringConstraints(strip_whitespace=True, min_length=1, max_length=1000),
    ]


class ReponseAnalyse(BaseModel):
    spam: bool
    label: str
    probabilite_spam: float


@app.exception_handler(RequestValidationError)
async def erreur_validation(request: Request, exc: RequestValidationError) -> JSONResponse:
    return JSONResponse(
        status_code=422,
        content={
            "status": 422,
            "message": "Le texte doit contenir entre 1 et 1000 caractères.",
        },
    )


@app.get("/api/sante")
def sante() -> dict[str, str]:
    return {"statut": "ok"}


@app.get("/api/modele")
def infos_modele(request: Request) -> dict[str, object]:
    return request.app.state.metriques


@app.post("/api/analyser", response_model=ReponseAnalyse)
def analyser(requete: RequeteAnalyse, request: Request) -> ReponseAnalyse:
    model = request.app.state.modele
    probability = float(model.predict_proba([requete.texte])[0][request.app.state.index_spam])
    is_spam = probability >= 0.5
    return ReponseAnalyse(
        spam=is_spam,
        label="spam" if is_spam else "ham",
        probabilite_spam=round(probability, 4),
    )
