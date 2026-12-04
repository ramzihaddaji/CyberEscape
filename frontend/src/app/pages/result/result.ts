import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { getApiErrorMessage } from '../../core/api/api-error';
import { GameResultResponse } from '../../core/api/api.models';
import { GameService } from '../../core/services/game.service';

@Component({
  imports: [RouterLink],
  selector: 'app-result',
  styleUrl: './result.scss',
  templateUrl: './result.html',
})
export class Result implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly gameService = inject(GameService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  protected result: GameResultResponse | null = null;
  protected isLoading = true;
  protected errorMessage = '';
  private activeSessionCode = '';

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      const sessionCode = params.get('sessionCode');
      if (!sessionCode) {
        this.activeSessionCode = '';
        this.result = null;
        this.errorMessage = 'Aucun code de session ne permet de charger ce rapport.';
        this.isLoading = false;
        this.changeDetector.markForCheck();
        return;
      }

      this.activeSessionCode = sessionCode;
      this.result = null;
      this.isLoading = true;
      this.errorMessage = '';
      this.gameService.getResult(sessionCode).pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
        next: (result) => {
          if (this.activeSessionCode !== sessionCode) {
            return;
          }
          this.result = result;
          this.isLoading = false;
          this.changeDetector.markForCheck();
        },
        error: (error: unknown) => {
          if (this.activeSessionCode !== sessionCode) {
            return;
          }
          this.errorMessage = getApiErrorMessage(error, 'Impossible de charger le rapport de mission.');
          this.isLoading = false;
          this.changeDetector.markForCheck();
        },
      });
    });
  }

  protected get elapsedTime(): string {
    const elapsedSeconds = Math.max(0, this.result?.elapsedSeconds ?? 0);
    const minutes = Math.floor(elapsedSeconds / 60);
    const seconds = elapsedSeconds % 60;
    return `${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}`;
  }
}
