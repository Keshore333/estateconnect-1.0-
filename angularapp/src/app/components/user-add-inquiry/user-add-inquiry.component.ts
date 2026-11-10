import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { PropertyInquiryService } from '../../services/property-inquiry.service';
import { PropertyService } from '../../services/property.service';
import { AuthService } from '../../services/auth.service';
import { Property } from '../../models/property.model';
import { PropertyInquiry } from '../../models/property-inquiry.model';
import { RULES, outOfRange, todayIso, trimmedLength } from '../../shared/validation-rules';
import {
  DEFAULT_PRIORITY,
  INQUIRY_PRIORITIES,
  STATUS_PENDING,
  USER_PROPERTIES_ROUTE
} from '../../shared/inquiry.constants';

/** Query parameter that pre-selects a property, e.g. ?propertyId=3 */
const PROPERTY_ID_PARAM = 'propertyId';

/**
 * Form where a logged-in user sends an inquiry about a property.
 *
 * The property can be pre-selected from the URL (?propertyId=…). Every field
 * is validated before sending, with the same rules the backend enforces.
 */
@Component({
  selector: 'app-user-add-inquiry',
  templateUrl: './user-add-inquiry.component.html',
  styleUrls: ['./user-add-inquiry.component.css']
})
export class UserAddInquiryComponent implements OnInit {
  properties: Property[] = [];
  selectedPropertyId: number | null = null;
  message = '';
  priority: string = DEFAULT_PRIORITY;
  contactDetails = '';

  submitted = false;
  loading = false;
  showSuccessModal = false;
  errorMessage = '';
  readonly rules = RULES;
  readonly priorities: readonly string[] = INQUIRY_PRIORITIES;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private inquiryService: PropertyInquiryService,
    private propertyService: PropertyService,
    private authService: AuthService
  ) {}

  /** Reads the optional pre-selected property and loads the property list. */
  ngOnInit(): void {
    const queryPropertyId = this.route.snapshot.queryParamMap.get(PROPERTY_ID_PARAM);
    if (queryPropertyId) {
      this.selectedPropertyId = Number(queryPropertyId);
    }

    this.propertyService.getAllProperties().subscribe({
      next: (data) => {
        this.properties = data || [];
        if (!this.selectedPropertyId && this.properties.length > 0) {
          this.selectedPropertyId = this.properties[0].propertyId || null;
        }
      }
    });
  }

  /** True when the message is filled in but too short or too long. */
  get messageLengthInvalid(): boolean {
    return outOfRange(this.message, RULES.messageMin, RULES.textMax);
  }

  /** True when the contact field is empty. */
  get contactMissing(): boolean {
    return trimmedLength(this.contactDetails) === 0;
  }

  /** True when contact details are filled in but have no valid email or 10-digit phone, or are too long. */
  get contactInvalid(): boolean {
    const contact = this.contactDetails.trim();
    return contact.length > 0 &&
      (contact.length < RULES.contactMin || contact.length > RULES.textMax || !RULES.contactPattern.test(contact));
  }

  /** True when the priority is not one of the allowed values. */
  get priorityInvalid(): boolean {
    return !this.priorities.includes(this.priority);
  }

  /** Validates the form and sends the inquiry. */
  submitInquiry(): void {
    this.submitted = true;
    this.errorMessage = '';
    this.message = this.message.trim();
    this.contactDetails = this.contactDetails.trim();

    if (!this.message || !this.priority || !this.selectedPropertyId) {
      return;
    }
    if (this.messageLengthInvalid || this.contactMissing || this.contactInvalid || this.priorityInvalid) {
      return;
    }

    const userId = this.authService.getUserId();
    if (!userId) {
      // Never fall back to another user's id: the inquiry would be saved under the wrong account.
      this.errorMessage = 'Your session has expired. Please log in again.';
      return;
    }

    const inquiry: PropertyInquiry = {
      message: this.message,
      priority: this.priority,
      status: STATUS_PENDING,
      contactDetails: this.contactDetails,
      inquiryDate: todayIso(),
      user: { userId },
      property: { propertyId: this.selectedPropertyId }
    };

    this.loading = true;
    this.inquiryService.addInquiry(inquiry).subscribe({
      next: () => {
        this.loading = false;
        this.showSuccessModal = true;
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage = err?.error?.message || 'Failed to submit inquiry. Please try again.';
      }
    });
  }

  /** Closes the success pop-up and returns to the property list. */
  onModalOk(): void {
    this.showSuccessModal = false;
    this.router.navigate([USER_PROPERTIES_ROUTE]);
  }
}
