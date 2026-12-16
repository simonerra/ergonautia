import { Component, input } from '@angular/core';
import { RouterLink } from '@angular/router';

/** The buttons at the end of a form: submit it, or cancel and go back to the list. */
@Component({
  selector: 'app-form-actions',
  imports: [RouterLink],
  templateUrl: './form-actions.html',
})
export class FormActions {
  readonly submitLabel = input.required<string>();
  readonly disabled = input(false);
}
