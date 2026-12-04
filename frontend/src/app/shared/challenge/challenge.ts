import { Component, EventEmitter, Input, OnChanges, Output } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';

@Component({
  imports: [ReactiveFormsModule],
  selector: 'app-challenge',
  styleUrl: './challenge.scss',
  templateUrl: './challenge.html',
})
export class Challenge implements OnChanges {
  @Input() title = 'SQL Injection';
  @Input() description = 'Review the vulnerable authentication query.';
  @Input() question = '';
  @Input() fileName = 'gateway_auth.php';
  @Input() evidenceFormat = 'PHP // READ ONLY';
  @Input() disabled = true;
  @Output() answerSubmitted = new EventEmitter<string>();

  protected readonly answerForm = new FormGroup({
    answer: new FormControl('', {
      nonNullable: true,
      validators: [Validators.required, Validators.maxLength(500)],
    }),
  });

  ngOnChanges(): void {
    const answerControl = this.answerForm.controls.answer;
    if (this.disabled) {
      answerControl.disable({ emitEvent: false });
    } else {
      answerControl.enable({ emitEvent: false });
    }
  }

  protected submitAnswer(): void {
    if (this.disabled || this.answerForm.invalid) {
      return;
    }

    this.answerSubmitted.emit(this.answerForm.controls.answer.value.trim());
  }
}
