import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { forkJoin, map, of, switchMap } from 'rxjs';
import { getApiErrorMessage } from '../../core/api/api-error';
import {
  AnswerResponse,
  GameStateResponse,
  MissionChallenge,
  MissionResponse,
} from '../../core/api/api.models';
import { ChallengeService } from '../../core/services/challenge.service';
import { GameService } from '../../core/services/game.service';
import { MissionService } from '../../core/services/mission.service';
import { Challenge } from '../../shared/challenge/challenge';
import { Hint } from '../../shared/hint/hint';
import { Mission } from '../../shared/mission/mission';

@Component({
  imports: [Challenge, Hint, Mission, RouterLink],
  selector: 'app-game',
  styleUrl: './game.scss',
  templateUrl: './game.html',
})
export class Game implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);
  private readonly gameService = inject(GameService);
  private readonly missionService = inject(MissionService);
  private readonly challengeService = inject(ChallengeService);
  private activeSessionCode = '';

  protected state: GameStateResponse | null = null;
  protected missions: MissionResponse[] = [];
  protected challengeSequence: MissionChallenge[] = [];
  protected isLoading = true;
  protected isLoadingSequence = false;
  protected isBusy = false;
  protected errorMessage = '';
  protected sequenceError = '';
  protected feedbackMessage = '';
  protected feedbackType: 'success' | 'error' = 'success';
  protected hintVisible = false;
  protected hintText = '';
  protected hintFeedback = '';

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      const sessionCode = params.get('sessionCode');
      if (sessionCode) {
        this.loadGame(sessionCode);
      } else {
        this.startGame();
      }
    });
  }

  protected startGame(): void {
    this.isLoading = true;
    this.isBusy = false;
    this.errorMessage = '';
    this.gameService.startGame().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (state) => {
        this.state = state;
        this.activeSessionCode = state.sessionCode;
        this.isLoading = false;
        this.resetChallengeFeedback();
        this.changeDetector.markForCheck();
        void this.router.navigate(['/game', state.sessionCode], { replaceUrl: true });
      },
      error: (error: unknown) => {
        this.state = null;
        this.errorMessage = getApiErrorMessage(error, 'Impossible de démarrer la mission.');
        this.isLoading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected retryLoad(): void {
    const sessionCode = this.route.snapshot.paramMap.get('sessionCode');
    if (sessionCode) {
      this.loadGame(sessionCode);
    } else {
      this.startGame();
    }
  }

  protected submitAnswer(answer: string): void {
    const state = this.state;
    if (!state || state.status !== 'IN_PROGRESS' || this.isBusy) {
      return;
    }

    this.isBusy = true;
    this.errorMessage = '';
    this.feedbackMessage = '';
    this.gameService.submitAnswer(
      state.sessionCode,
      state.currentChallenge.id,
      answer,
    ).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (response) => this.handleAnswerResponse(state, response),
      error: (error: unknown) => {
        this.errorMessage = getApiErrorMessage(error, 'Impossible de vérifier la réponse.');
        this.isBusy = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  protected requestHint(): void {
    const state = this.state;
    if (!state || state.status !== 'IN_PROGRESS' || this.isBusy) {
      return;
    }

    this.isBusy = true;
    this.errorMessage = '';
    this.gameService.getHint(state.sessionCode, state.currentChallenge.id)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: (response) => {
          if (state.sessionCode !== this.activeSessionCode) {
            return;
          }
          this.state = {
            ...state,
            score: response.totalScore,
            hintUsed: response.hintUsed,
            hintPenalty: state.hintPenalty + (response.penaltyApplied ? response.penaltyPoints : 0),
          };
          this.hintText = response.hint;
          this.hintVisible = true;
          this.hintFeedback = response.penaltyApplied
            ? `Pénalité de ${response.penaltyPoints} points enregistrée pour cette énigme.`
            : 'Cet indice a déjà été pénalisé ; sa consultation est maintenant gratuite.';
          this.isBusy = false;
          this.changeDetector.markForCheck();
        },
        error: (error: unknown) => {
          this.errorMessage = getApiErrorMessage(error, 'Impossible de récupérer cet indice.');
          this.isBusy = false;
          this.changeDetector.markForCheck();
        },
      });
  }

  protected get progressPercent(): number {
    if (!this.state || this.missions.length === 0) {
      return 0;
    }
    return Math.min(100, Math.round(
      (this.state.currentMission.orderIndex / this.missions.length) * 100,
    ));
  }

  protected isActiveChallenge(challenge: MissionChallenge): boolean {
    return challenge.id === this.state?.currentChallenge.id;
  }

  protected isCompletedChallenge(challenge: MissionChallenge): boolean {
    return !!this.state && challenge.mission.orderIndex < this.state.currentMission.orderIndex;
  }

  protected challengeSequenceStatus(challenge: MissionChallenge): string {
    if (this.isActiveChallenge(challenge)) {
      return 'EN COURS';
    }
    return this.isCompletedChallenge(challenge) ? 'RESTAURE' : 'VERROUILLE';
  }

  protected get evidenceFileName(): string {
    switch (this.state?.currentMission.category) {
      case 'CRYPTOGRAPHY':
        return 'intercept.txt';
      case 'DIGITAL FORENSICS':
        return 'auth_server.log';
      default:
        return 'gateway_auth.php';
    }
  }

  protected get evidenceFormat(): string {
    switch (this.state?.currentMission.category) {
      case 'CRYPTOGRAPHY':
        return 'CIPHER TEXT // READ ONLY';
      case 'DIGITAL FORENSICS':
        return 'SERVER LOG // READ ONLY';
      default:
        return 'PHP // READ ONLY';
    }
  }

  private loadGame(sessionCode: string): void {
    if (this.state?.sessionCode === sessionCode && this.activeSessionCode === sessionCode) {
      return;
    }

    this.activeSessionCode = sessionCode;
    this.state = null;
    this.isLoading = true;
    this.isBusy = false;
    this.errorMessage = '';
    this.sequenceError = '';
    this.resetChallengeFeedback();
    this.gameService.getGame(sessionCode).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (state) => {
        if (this.activeSessionCode !== sessionCode) {
          return;
        }
        this.state = state;
        this.isLoading = false;
        this.loadMissionSequence(sessionCode);
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        if (this.activeSessionCode !== sessionCode) {
          return;
        }
        this.errorMessage = getApiErrorMessage(error, 'Impossible de charger cette session.');
        this.isLoading = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  private loadMissionSequence(sessionCode: string): void {
    this.isLoadingSequence = true;
    this.sequenceError = '';
    this.missionService.getMissions().pipe(
      switchMap((missions) => {
        if (missions.length === 0) {
          return of({ missions, challengesByMission: [] });
        }
        return forkJoin(
          missions.map((mission) => this.challengeService.getChallengesForMission(mission.id)),
        ).pipe(map((challengesByMission) => ({ missions, challengesByMission })));
      }),
    ).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: ({ missions, challengesByMission }) => {
        if (this.activeSessionCode !== sessionCode) {
          return;
        }
        this.missions = missions;
        this.challengeSequence = missions.flatMap((mission, index) =>
          (challengesByMission[index] ?? []).map((challenge) => ({ ...challenge, mission })),
        );
        this.isLoadingSequence = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        if (this.activeSessionCode !== sessionCode) {
          return;
        }
        this.sequenceError = getApiErrorMessage(error, 'Impossible de charger la progression des missions.');
        this.isLoadingSequence = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  private handleAnswerResponse(state: GameStateResponse, response: AnswerResponse): void {
    if (state.sessionCode !== this.activeSessionCode) {
      return;
    }

    this.state = {
      ...state,
      score: response.totalScore,
      attempts: state.attempts + 1,
      status: response.gameStatus,
      challengeStatus: response.challengeStatus,
      attemptsUsed: response.attemptsUsed,
      maxAttempts: response.maxAttempts,
      attemptsRemaining: response.attemptsRemaining,
    };

    if (!response.correct) {
      this.isBusy = false;
      this.feedbackType = 'error';
      this.feedbackMessage = response.gameStatus === 'FAILED'
        ? 'Nombre maximal de tentatives atteint. La mission est terminée.'
        : `Réponse incorrecte. Il vous reste ${response.attemptsRemaining} tentative(s).`;
      this.changeDetector.markForCheck();
      if (response.gameStatus !== 'IN_PROGRESS') {
        void this.router.navigate(['/result', state.sessionCode]);
      }
      return;
    }

    this.feedbackType = 'success';
    this.feedbackMessage = 'Bonne réponse. Le système suivant est déverrouillé.';
    this.hintVisible = false;
    this.hintText = '';
    this.hintFeedback = '';
    this.changeDetector.markForCheck();
    if (response.gameStatus !== 'IN_PROGRESS') {
      this.isBusy = false;
      void this.router.navigate(['/result', state.sessionCode]);
      return;
    }

    this.gameService.getGame(state.sessionCode).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (updatedState) => {
        if (this.activeSessionCode !== state.sessionCode) {
          return;
        }
        this.state = updatedState;
        this.isBusy = false;
        this.loadMissionSequence(state.sessionCode);
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.errorMessage = getApiErrorMessage(error, 'Réponse validée, mais impossible de charger la mission suivante.');
        this.isBusy = false;
        this.changeDetector.markForCheck();
      },
    });
  }

  private resetChallengeFeedback(): void {
    this.feedbackMessage = '';
    this.feedbackType = 'success';
    this.hintVisible = false;
    this.hintText = '';
    this.hintFeedback = '';
  }
}
