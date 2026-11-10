import { Component, OnInit } from '@angular/core';
import { PropertyInquiryService } from '../../services/property-inquiry.service';
import { AuthService } from '../../services/auth.service';
import { PropertyInquiry } from '../../models/property-inquiry.model';
import {
  DEFAULT_PROPERTY_LABEL,
  FALLBACK_PROPERTY_LABEL,
  INQUIRY_PAGE_SIZE,
  NO_RESPONSE_LABEL,
  STATUS_PENDING,
  STATUS_RESOLVED
} from '../../shared/inquiry.constants';

/**
 * "My Inquiries" page: the logged-in user's inquiries with the admin's
 * response, one page at a time.
 */
@Component({
  selector: 'app-user-view-inquiry',
  templateUrl: './user-view-inquiry.component.html',
  styleUrls: ['./user-view-inquiry.component.css']
})
export class UserViewInquiryComponent implements OnInit {
  inquiries: PropertyInquiry[] = [];
  loading = false;
  errorMessage = '';

  // Labels used by the template.
  readonly statusResolved = STATUS_RESOLVED;
  readonly statusPending = STATUS_PENDING;
  readonly noResponseLabel = NO_RESPONSE_LABEL;

  // Pagination
  page = 0;
  size = INQUIRY_PAGE_SIZE;
  totalPages = 0;
  totalElements = 0;

  constructor(
    private inquiryService: PropertyInquiryService,
    private authService: AuthService
  ) {}

  /** Loads the first page when the page opens. */
  ngOnInit(): void {
    this.loadUserInquiries();
  }

  /** Loads the current page of the logged-in user's inquiries. */
  loadUserInquiries(): void {
    const userId = this.authService.getUserId();
    if (!userId) {
      // Never fall back to another user's id: that would show someone else's inquiries.
      this.errorMessage = 'Your session has expired. Please log in again.';
      return;
    }

    this.loading = true;
    this.inquiryService.searchUserInquiries(userId, '', this.page, this.size).subscribe({
      next: (data) => {
        this.inquiries = data.content || [];
        this.totalPages = data.totalPages || 0;
        this.totalElements = data.totalElements || 0;
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  /** Loads the next page, if there is one. */
  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadUserInquiries();
    }
  }

  /** Loads the previous page, if there is one. */
  previousPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadUserInquiries();
    }
  }

  /**
   * Text for the Property column: title, else "Property #id".
   * @param inquiry the row's inquiry
   */
  getPropertyTitle(inquiry: PropertyInquiry): string {
    const p = inquiry?.property || inquiry?.Property;
    if (!p) return DEFAULT_PROPERTY_LABEL;
    return p.title || FALLBACK_PROPERTY_LABEL + (p.propertyId || '');
  }
}
