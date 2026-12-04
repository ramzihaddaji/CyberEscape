import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { API_BASE_URL } from '../api/api.config';
import { MissionResponse } from '../api/api.models';

@Injectable({ providedIn: 'root' })
export class MissionService {
  private readonly http = inject(HttpClient);

  getMissions(): Observable<MissionResponse[]> {
    return this.http.get<MissionResponse[]>(`${API_BASE_URL}/missions`);
  }

  getMission(id: number): Observable<MissionResponse> {
    return this.http.get<MissionResponse>(`${API_BASE_URL}/missions/${id}`);
  }
}
