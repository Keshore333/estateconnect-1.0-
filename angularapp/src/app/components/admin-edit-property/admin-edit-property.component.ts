import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { Property } from '../../models/property.model';
import { PropertyService } from '../../services/property.service';
import { RULES, propertyFieldErrors, trimProperty } from '../../shared/validation-rules';
import {
  ADMIN_VIEW_PROPERTIES_ROUTE,
  PROPERTY_STATUSES,
  PROPERTY_TYPES,
  emptyProperty
} from '../../shared/property.constants';

/** Route parameter holding the property id, e.g. /admin/edit-property/:id */
const ID_PARAM = 'id';

/**
 * Admin form to edit an existing property.
 *
 * Loads the property named in the URL, validates every field with the same
 * rules the backend enforces, saves it, and returns to the property list.
 */
@Component({
  selector: 'app-admin-edit-property',
  templateUrl: './admin-edit-property.component.html',
  styleUrls: ['./admin-edit-property.component.css']
})
export class AdminEditPropertyComponent implements OnInit {

  /** Id of the property being edited, from the URL. */
  propertyId: number | null = null;

  property: Property = emptyProperty();

  submitted = false;
  loading = false;
  showSuccessModal = false;
  errorMessage = '';

  // Values used by the template.
  readonly rules = RULES;
  readonly types = PROPERTY_TYPES;
  readonly statuses = PROPERTY_STATUSES;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly propertyService: PropertyService
  ) {}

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

  /** Reads the property id from the URL and loads the property. */
  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get(ID_PARAM);

    if (idParam) {
      this.propertyId = Number(idParam);
      this.loadProperty(this.propertyId);
    }
  }

  /**
   * Loads the property into the form.
   * @param id the property id
   */
  private loadProperty(id: number): void {
    this.loading = true;

    this.propertyService.getPropertyById(id).subscribe({
      next: (property: Property) => {
        this.property = property;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.errorMessage = 'Failed to load property details.';
      }
    });
  }

  /** Validates the form and saves the changes; shows a success pop-up when done. */
  updateProperty(): void {
    this.submitted = true;
    this.errorMessage = '';
    trimProperty(this.property);

    if (this.hasErrors()) {
      return;
    }

    if (this.propertyId === null) {
      return;
    }

    this.loading = true;

    this.propertyService
      .updateProperty(this.propertyId, this.property)
      .subscribe({
        next: () => {
          this.loading = false;
          this.showSuccessModal = true;
        },
        error: (err) => {
          this.loading = false;
          this.errorMessage = err?.error?.message || 'Failed to update property.';
        }
      });
  }

  /** Closes the success pop-up and returns to the property list. */
  onModalOk(): void {
    this.showSuccessModal = false;
    this.router.navigate([ADMIN_VIEW_PROPERTIES_ROUTE]);
  }
}