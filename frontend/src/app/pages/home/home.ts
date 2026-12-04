import { ChangeDetectorRef, Component, DestroyRef, OnInit, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { getApiErrorMessage } from '../../core/api/api-error';
import { MissionResponse } from '../../core/api/api.models';
import { MissionService } from '../../core/services/mission.service';

@Component({
  imports: [RouterLink],
  selector: 'app-home',
  styleUrl: './home.scss',
  templateUrl: './home.html',
})
export class Home implements OnInit {
  private readonly missionService = inject(MissionService);
  private readonly changeDetector = inject(ChangeDetectorRef);
  private readonly destroyRef = inject(DestroyRef);

  protected missions: MissionResponse[] = [];
  protected isLoadingMissions = true;
  protected missionLoadError = '';

  ngOnInit(): void {
    this.missionService.getMissions().pipe(takeUntilDestroyed(this.destroyRef)).subscribe({
      next: (missions) => {
        this.missions = missions;
        this.isLoadingMissions = false;
        this.changeDetector.markForCheck();
      },
      error: (error: unknown) => {
        this.missionLoadError = getApiErrorMessage(error, 'Impossible de charger les missions.');
        this.isLoadingMissions = false;
        this.changeDetector.markForCheck();
      },
    });
  }
}
