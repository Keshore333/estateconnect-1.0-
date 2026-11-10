import { Component } from '@angular/core';
import { PropertyService } from '../../services/property.service';
import { Property } from '../../models/property.model';
import { RULES, propertyFieldErrors, trimProperty } from '../../shared/validation-rules';
import { PROPERTY_STATUSES, PROPERTY_TYPES, emptyProperty } from '../../shared/property.constants';

/**
 * Admin form to add a property.
 *
 * Every field is validated before sending, with the same rules the backend
 * enforces; a server-side validation message is shown if one comes back.
 */
@Component({
  selector: 'app-admin-add-property',
  templateUrl: './admin-add-property.component.html',
  styleUrls: ['./admin-add-property.component.css']
})
export class AdminAddPropertyComponent {
  property: Property = emptyProperty();

  submitted = false;
  loading = false;
  showSuccessModal = false;
  errorMessage = '';

  // Values used by the template.
  readonly rules = RULES;
  readonly types = PROPERTY_TYPES;
  readonly statuses = PROPERTY_STATUSES;

  constructor(private propertyService: PropertyService) {}

  /** Format/length problems for each field (empty fields are reported by the "required" checks). */
  get fieldErrors() {
    return propertyFieldErrors(this.property);
  }

  /** True when any field is missing or invalid. */
  private hasErrors(): boolean {
    return !this.property.title ||
      !this.property.description ||
      !this.property.location ||
      !this.property.price ||
      this.property.price <= 0 ||
      !this.property.type ||
      !this.property.status ||
      Object.keys(this.fieldErrors).length > 0;
  }

  /** Validates the form and saves the property; shows a success pop-up when done. */
  addProperty(): void {
    this.submitted = true;
    this.errorMessage = '';
    trimProperty(this.property);

    if (this.hasErrors()) {
      this.errorMessage = 'Failed to add property.';
      return;
    }

    this.loading = true;
    this.propertyService.addProperty(this.property).subscribe({
      next: () => {
        this.loading = false;
        this.showSuccessModal = true;
      },
      error: (err) => {
        this.loading = false;
        // Show the server's validation message when there is one.
        this.errorMessage = err?.error?.message || 'Failed to add property.';
      }
    });
  }

  /** Closes the success pop-up and clears the form for the next property. */
  closeSuccessModal(): void {
    this.showSuccessModal = false;
    this.resetForm();
  }

  /** Hides the error message. */
  closeError(): void {
    this.errorMessage = '';
  }

  /** Empties the form and its validation state. */
  private resetForm(): void {
    this.submitted = false;
    this.property = emptyProperty();
  }
}
