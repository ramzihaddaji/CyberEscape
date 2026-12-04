import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../api/api.config';
import { ChallengeResponse } from '../api/api.models';

@Injectable({ providedIn: 'root' })
export class ChallengeService {
  private readonly http = inject(HttpClient);

  getChallengesForMission(missionId: number): Observable<ChallengeResponse[]> {
    return this.http.get<ChallengeResponse[]>(
      `${API_BASE_URL}/challenges/mission/${missionId}`,
    );
  }
}
