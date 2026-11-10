
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FeedbackService } from '../../services/feedback.service';
import { PropertyService } from '../../services/property.service';
import { AuthService } from '../../services/auth.service';
import { Property } from '../../models/property.model';
import { Feedback } from '../../models/feedback.model';
import { RULES, outOfRange, todayIso } from '../../shared/validation-rules';

@Component({
  selector: 'app-user-add-feedback',
  templateUrl: './user-add-feedback.component.html',
  styleUrls: ['./user-add-feedback.component.css']
})
export class UserAddFeedbackComponent implements OnInit {
  properties: Property[] = [];
  feedbackText = '';
  date = todayIso();
  /** Latest date the date picker allows (no future dates). */
  readonly maxDate = todayIso();
  readonly rules = RULES;
  readonly categories = ['Service', 'Pricing', 'Quality'];
  category = 'Service';
  selectedPropertyId: number | null = null;

  submitted = false;
  loading = false;
  showSuccessModal = false;
  showErrorModal = false;

  constructor(
    private feedbackService: FeedbackService,
    private propertyService: PropertyService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.propertyService.getAllProperties().subscribe({
      next: (data) => {
        this.properties = data || [];
        if (this.properties.length > 0) {
          this.selectedPropertyId = this.properties[0].propertyId || null;
        }
      }
    });
  }

  /** Message is filled in but too short or too long. */
  get textLengthInvalid(): boolean {
    return outOfRange(this.feedbackText, RULES.feedbackMin, RULES.textMax);
  }

  get dateMissing(): boolean {
    return !this.date;
  }

  /** yyyy-MM-dd strings compare correctly as text. */
  get dateInFuture(): boolean {
    return !!this.date && this.date > this.maxDate;
  }

  get categoryInvalid(): boolean {
    return !this.categories.includes(this.category);
  }

  submitFeedback(): void {
    this.submitted = true;
    this.feedbackText = this.feedbackText.trim();

    // Kept from the original form: an empty message or category also opens the error pop-up.
    if (!this.feedbackText || !this.category) {
      this.showErrorModal = true;
      return;
    }

    // Other problems are shown under each field.
    if (this.textLengthInvalid || this.dateMissing || this.dateInFuture || this.categoryInvalid) {
      return;
    }

    // The backend sets the user from the login token; no id here means the session is gone.
    const userId = this.authService.getUserId();
    if (!userId) {
      this.router.navigate(['/login']);
      return;
    }

    const feedback: Feedback = {
      feedbackText: this.feedbackText,
      date: this.date,
      category: this.category,
      user: { userId: userId },
      User: { userId: userId }
    };

    if (this.selectedPropertyId) {
      feedback.property = { propertyId: this.selectedPropertyId };
      feedback.Property = { propertyId: this.selectedPropertyId };
    }
    
    this.loading = true;
    this.feedbackService.sendFeedback(feedback).subscribe({
      next: () => {
        this.loading = false;
        this.showSuccessModal = true;
      },   
      error: () => {
        this.loading = false;
        this.showErrorModal = true;
      }
    });
  }

  closeErrorModal(): void {
    this.showErrorModal = false;
  }

  onSuccessModalOk(): void {
    this.showSuccessModal = false;
    this.router.navigate(['/user/view-feedback']);
  }
}
