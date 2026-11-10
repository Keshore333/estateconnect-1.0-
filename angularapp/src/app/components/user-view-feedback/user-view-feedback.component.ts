import { Component, OnInit } from '@angular/core';
import { FeedbackService } from '../../services/feedback.service';
import { AuthService } from '../../services/auth.service';
import { Feedback } from '../../models/feedback.model';

@Component({
  selector: 'app-user-view-feedback',
  templateUrl: './user-view-feedback.component.html',
  styleUrls: ['./user-view-feedback.component.css']
})
export class UserViewFeedbackComponent implements OnInit {
  feedbacks: Feedback[] = [];
  loading = false;
  showDeleteModal = false;
  selectedFeedbackId: number | null = null;

  // Pagination state
  page = 0;
  size = 10;
  totalPages = 0;
  totalElements = 0;

  /** Shown when the user id is missing from the session. */
  errorMessage = '';

  constructor(
    private feedbackService: FeedbackService,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.loadUserFeedbacks();
  }

  loadUserFeedbacks(): void {
    const userId = this.authService.getUserId();
    if (!userId) {
      // Never fall back to another user's id: that would show someone else's feedback.
      this.errorMessage = 'Your session has expired. Please log in again.';
      return;
    }
    this.loading = true;
    this.feedbackService.searchUserFeedbacks(userId, '', this.page, this.size).subscribe({
      next: (data) => {
        this.feedbacks = data.content || [];
        this.totalPages = data.totalPages || 0;
        this.totalElements = data.totalElements || 0;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadUserFeedbacks();
    }
  }

  previousPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadUserFeedbacks();
    }
  }

  /**
   * Row number across pages: row 1 of page 2 is 11 when the page size is 10.
   * @param index the row's position on the current page, from 0
   */
  rowNumber(index: number): number {
    return this.page * this.size + index + 1;
  }

  getPropertyTitle(fb: Feedback): string {

    if (!fb) {
      return 'General';
    }
  
    const property: any =
      fb.property || fb.Property;
  
    if (!property) {
      return 'General';
    }
  
    return (
      property.title ||
      (property.propertyId
        ? 'Property #' + property.propertyId
        : 'General')
    );
  }

  getTagsList(aiTags?: string): string[] {
    if (!aiTags) return [];
    return aiTags.split(',').map(t => t.trim()).filter(t => t.length > 0);
  }

  confirmDelete(feedbackId?: number): void {
    if (!feedbackId) return;
    this.selectedFeedbackId = feedbackId;
    this.showDeleteModal = true;
  }

  cancelDelete(): void {
    this.showDeleteModal = false;
    this.selectedFeedbackId = null;
  }

  executeDelete(): void {
    if (!this.selectedFeedbackId) return;
    this.feedbackService.deleteFeedback(this.selectedFeedbackId).subscribe({
      next: () => {
        this.showDeleteModal = false;
        this.selectedFeedbackId = null;
        this.loadUserFeedbacks();
      },
      error: () => {
        this.showDeleteModal = false;
        this.selectedFeedbackId = null;
      }
    });
  }
}
