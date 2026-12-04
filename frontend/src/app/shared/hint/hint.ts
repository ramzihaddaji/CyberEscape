import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  imports: [],
  selector: 'app-hint',
  styleUrl: './hint.scss',
  templateUrl: './hint.html',
})
export class Hint {
  @Input() disabled = true;
  @Input() hintVisible = false;
  @Input() hintText = '';
  @Input() hintFeedback = '';
  @Output() hintRequested = new EventEmitter<void>();
}
