import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../api/api.config';
import {
  AnswerResponse,
  GameResultResponse,
  GameStateResponse,
  HintRequest,
  HintResponse,
  SubmitAnswerRequest,
} from '../api/api.models';

@Injectable({ providedIn: 'root' })
export class GameService {
  private readonly http = inject(HttpClient);

  startGame(): Observable<GameStateResponse> {
    return this.http.post<GameStateResponse>(`${API_BASE_URL}/game/start`, null);
  }

  getGame(sessionCode: string): Observable<GameStateResponse> {
    return this.http.get<GameStateResponse>(this.sessionUrl(sessionCode));
  }

  submitAnswer(sessionCode: string, challengeId: number, answer: string): Observable<AnswerResponse> {
    const request: SubmitAnswerRequest = {
      challengeId,
      answer,
    };
    return this.http.post<AnswerResponse>(`${this.sessionUrl(sessionCode)}/answer`, request);
  }

  getHint(sessionCode: string, challengeId: number): Observable<HintResponse> {
    const request: HintRequest = {
      challengeId,
    };
    return this.http.post<HintResponse>(`${this.sessionUrl(sessionCode)}/hint`, request);
  }

  getResult(sessionCode: string): Observable<GameResultResponse> {
    return this.http.get<GameResultResponse>(`${this.sessionUrl(sessionCode)}/result`);
  }

  private sessionUrl(sessionCode: string): string {
    return `${API_BASE_URL}/game/${encodeURIComponent(sessionCode)}`;
  }
}
