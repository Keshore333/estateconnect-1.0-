import { Component, OnInit } from '@angular/core';
import { PropertyInquiryService } from '../../services/property-inquiry.service';
import { PropertyInquiry } from '../../models/property-inquiry.model';
import { DateRange, NO_DATE_RANGE } from '../../shared/date-range';
import { RULES, outOfRange, todayIso, trimmedLength } from '../../shared/validation-rules';
import {
  ALL_PRIORITIES,
  ALL_STATUSES,
  FALLBACK_PROPERTY_LABEL,
  FALLBACK_USER_LABEL,
  INQUIRY_PAGE_SIZE,
  INQUIRY_PRIORITIES,
  INQUIRY_STATUSES,
  PRIORITY_HIGH,
  PRIORITY_MEDIUM,
  STATUS_RESOLVED
} from '../../shared/inquiry.constants';

/**
 * Admin page listing every inquiry.
 *
 * Supports keyword search, priority, status and date filters and server-side
 * pagination. Rows come in the backend's workflow order: Pending, Resolved,
 * Closed; High, Medium, Low inside each; newest first. From each row the admin can change the status, add a response
 * (pop-up) or delete the inquiry (confirmation pop-up).
 */
@Component({
  selector: 'app-admin-view-inquiry',
  templateUrl: './admin-view-inquiry.component.html',
  styleUrls: ['./admin-view-inquiry.component.css']
})
export class AdminViewInquiryComponent implements OnInit {
  inquiries: PropertyInquiry[] = [];

  // Values used by the template dropdowns.
  readonly statuses = INQUIRY_STATUSES;
  readonly priorities = INQUIRY_PRIORITIES;
  readonly allStatuses = ALL_STATUSES;
  readonly allPriorities = ALL_PRIORITIES;
  readonly priorityHigh = PRIORITY_HIGH;
  readonly priorityMedium = PRIORITY_MEDIUM;
  readonly rules = RULES;

  // Search, filters and pagination
  keyword = '';
  selectedPriority: string = ALL_PRIORITIES;
  selectedStatus: string = ALL_STATUSES;
  /** Inquiry date range from the date filter; empty = all dates. */
  dateRange: DateRange = NO_DATE_RANGE;
  page = 0;
  size = INQUIRY_PAGE_SIZE;
  totalElements = 0;
  totalPages = 0;
  loading = false;

  // Response pop-up
  showResponseModal = false;
  selectedInquiry: PropertyInquiry | null = null;
  adminResponseText = '';
  responseStatus: string = STATUS_RESOLVED;
  responseSubmitted = false;
  responseError = '';

  /** Error shown at the top of the page when a status change is rejected. */
  actionError = '';

  // Delete pop-up
  showDeleteModal = false;
  inquiryToDeleteId: number | null = null;

  constructor(private inquiryService: PropertyInquiryService) {}

  /** Loads the first page when the page opens. */
  ngOnInit(): void {
    this.loadInquiries();
  }

  /** Loads the current page using the keyword, priority, status and date filters. */
  loadInquiries(): void {
    this.loading = true;
    const status = this.selectedStatus === ALL_STATUSES ? '' : this.selectedStatus;
    const priority = this.selectedPriority === ALL_PRIORITIES ? '' : this.selectedPriority;

    this.inquiryService
      .searchInquiries({ keyword: this.keyword, status, priority, ...this.dateRange }, this.page, this.size)
      .subscribe({
        next: (data) => {
          this.inquiries = data.content || [];
          this.totalElements = data.totalElements || 0;
          this.totalPages = data.totalPages || 0;
          this.loading = false;
        },
        error: () => {
          this.loading = false;
        }
      });
  }

  /** A filter changed: go back to the first page and reload. */
  onFilterChange(): void {
    this.page = 0;
    this.loadInquiries();
  }

  /**
   * The date filter changed: keep the new dates and reload from page 1.
   * @param range the chosen dates, empty strings for "all time"
   */
  onDateRangeChange(range: DateRange): void {
    this.dateRange = range;
    this.onFilterChange();
  }

  /** Current filters for the Excel export, so it contains the same rows as the screen. */
  get exportFilters(): Record<string, string> {
    return {
      keyword: this.keyword,
      status: this.selectedStatus,
      priority: this.selectedPriority,
      ...this.dateRange
    };
  }

  /** The search button or Enter was pressed: go back to the first page and reload. */
  onSearch(): void {
    this.page = 0;
    this.loadInquiries();
  }

  /** Loads the next page, if there is one. */
  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadInquiries();
    }
  }

  /** Loads the previous page, if there is one. */
  prevPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadInquiries();
    }
  }

  /**
   * Saves a new status chosen in a row's dropdown.
   * @param inquiry   the inquiry being changed
   * @param newStatus the selected status
   */
  onStatusChange(inquiry: PropertyInquiry, newStatus: string): void {
    inquiry.status = newStatus;
    if (inquiry.inquiryId) {
      this.actionError = '';
      this.inquiryService.updateInquiry(inquiry.inquiryId, inquiry).subscribe({
        next: () => this.loadInquiries(),
        error: (err) => {
          this.actionError = err?.error?.message || 'Could not update the status. Please try again.';
          this.loadInquiries();
        }
      });
    }
  }

  /**
   * Opens the response pop-up, pre-filled with any existing response.
   * @param inquiry the inquiry to answer
   */
  openResponseModal(inquiry: PropertyInquiry): void {
    this.selectedInquiry = inquiry;
    this.adminResponseText = inquiry.adminResponse || '';
    this.responseStatus = inquiry.status || STATUS_RESOLVED;
    this.responseSubmitted = false;
    this.responseError = '';
    this.showResponseModal = true;
  }

  /** Closes the response pop-up without saving. */
  closeResponseModal(): void {
    this.showResponseModal = false;
    this.selectedInquiry = null;
    this.adminResponseText = '';
  }

  /** True when the response box is empty. */
  get responseMissing(): boolean {
    return trimmedLength(this.adminResponseText) === 0;
  }

  /** True when the response is filled in but too short or too long. */
  get responseLengthInvalid(): boolean {
    return outOfRange(this.adminResponseText, RULES.adminResponseMin, RULES.textMax);
  }

  /** Validates and saves the response; keeps the pop-up open if the server rejects it. */
  submitResponse(): void {
    if (!this.selectedInquiry || !this.selectedInquiry.inquiryId) return;

    this.responseSubmitted = true;
    this.responseError = '';
    this.adminResponseText = this.adminResponseText.trim();
    if (this.responseMissing || this.responseLengthInvalid) return;

    const updated: PropertyInquiry = {
      ...this.selectedInquiry,
      adminResponse: this.adminResponseText,
      responseDate: todayIso(),
      status: this.responseStatus || STATUS_RESOLVED
    };

    this.inquiryService.updateInquiry(this.selectedInquiry.inquiryId, updated).subscribe({
      next: () => {
        this.closeResponseModal();
        this.loadInquiries();
      },
      error: (err) => {
        this.responseError = err?.error?.message || 'Could not save the response. Please try again.';
      }
    });
  }

  /**
   * Opens the delete confirmation pop-up.
   * @param inquiryId id of the inquiry to delete
   */
  openDeleteModal(inquiryId?: number): void {
    if (inquiryId) {
      this.inquiryToDeleteId = inquiryId;
      this.showDeleteModal = true;
    }
  }

  /** Closes the delete pop-up without deleting. */
  cancelDelete(): void {
    this.showDeleteModal = false;
    this.inquiryToDeleteId = null;
  }

  /** Deletes the selected inquiry and reloads the list. */
  confirmDelete(): void {
    if (this.inquiryToDeleteId) {
      this.inquiryService.deleteInquiry(this.inquiryToDeleteId).subscribe({
        next: () => this.afterDelete(),
        error: (err) => {
          this.actionError = err?.error?.message || 'Could not delete the inquiry. Please try again.';
          this.afterDelete();
        }
      });
    }
  }

  /**
   * Text for the User column: username, else email, else "User #id".
   * @param inquiry the row's inquiry
   */
  getUserDisplay(inquiry: PropertyInquiry): string {
    const u = inquiry?.user || inquiry?.User;
    if (!u) return '';
    return u.username || u.email || FALLBACK_USER_LABEL + (u.userId || '');
  }

  /**
   * Text for the Property column: title, else "Property #id".
   * @param inquiry the row's inquiry
   */
  getPropertyDisplay(inquiry: PropertyInquiry): string {
    const p = inquiry?.property || inquiry?.Property;
    if (!p) return '';
    return p.title || FALLBACK_PROPERTY_LABEL + (p.propertyId || '');
  }

  /**
   * The user's email for the Email column.
   * @param inquiry the row's inquiry
   */
  getUserEmail(inquiry: PropertyInquiry): string {
    return (inquiry?.user || inquiry?.User)?.email || '';
  }

  /**
   * The user's mobile number for the Mobile column.
   * @param inquiry the row's inquiry
   */
  getUserMobile(inquiry: PropertyInquiry): string {
    return (inquiry?.user || inquiry?.User)?.mobileNumber || '';
  }

  /** Closes the delete pop-up and reloads. */
  private afterDelete(): void {
    this.showDeleteModal = false;
    this.inquiryToDeleteId = null;
    this.loadInquiries();
  }
}
