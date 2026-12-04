import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting, HttpTestingController } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { API_BASE_URL } from '../api/api.config';
import { GameService } from './game.service';

describe('GameService', () => {
  let service: GameService;
  let httpTestingController: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [provideHttpClient(), provideHttpClientTesting()],
    });
    service = TestBed.inject(GameService);
    httpTestingController = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpTestingController.verify();
  });

  it('starts a session without sending client-controlled score data', () => {
    service.startGame().subscribe();

    const request = httpTestingController.expectOne(`${API_BASE_URL}/game/start`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toBeNull();
    request.flush({});
  });

  it('submits only the challenge id and answer for validation', () => {
    service.submitAnswer('session-code', 42, 'prepared statement').subscribe();

    const request = httpTestingController.expectOne(`${API_BASE_URL}/game/session-code/answer`);
    expect(request.request.method).toBe('POST');
    expect(request.request.body).toEqual({ challengeId: 42, answer: 'prepared statement' });
    expect(request.request.body).not.toHaveProperty('score');
    request.flush({});
  });
});
