import { Component, Input } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-mission',
  styleUrl: './mission.scss',
  templateUrl: './mission.html',
})
export class Mission {
  @Input() number = 1;
  @Input() category = 'WEB SECURITY';
  @Input() title = 'The Vulnerable Gateway';
  @Input() description = 'A compromised NEXUS portal is exposing the first clue.';
  @Input() difficulty = 'EASY';
}
