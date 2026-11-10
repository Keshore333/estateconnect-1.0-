import { Component, OnInit } from '@angular/core';
import { Feedback } from '../../models/feedback.model';
import { FeedbackService } from '../../services/feedback.service';
import { DateRange, NO_DATE_RANGE } from '../../shared/date-range';

/** Dropdown entries meaning "no filter"; also ignored by the Excel export. */
const ALL_CATEGORIES = 'All Categories';
const ALL_SENTIMENTS = 'All Sentiments';

/**
 * Admin page that lists all user feedback (route /admin/view-feedback).
 *
 * Loads feedback one page at a time from the backend search endpoint, newest
 * first. Category, sentiment and date filters are all applied by the backend,
 * so the page count, the totals and the Excel export match what is shown.
 * Each row can open small pop-ups with the author's profile and the property.
 */
@Component({
  selector: 'app-admin-view-feedback',
  templateUrl: './admin-view-feedback.component.html',
  styleUrls: ['./admin-view-feedback.component.css']
})
export class AdminViewFeedbackComponent implements OnInit {

  /** Rows of the current page. */
  feedbacks: Feedback[] = [];

  readonly allCategories = ALL_CATEGORIES;
  readonly allSentiments = ALL_SENTIMENTS;
  selectedCategory = ALL_CATEGORIES;
  selectedSentiment = ALL_SENTIMENTS;
  /** Feedback date range from the date filter; empty = all dates. */
  dateRange: DateRange = NO_DATE_RANGE;

  loading = false;

  // Pagination state
  page = 0;
  size = 10;
  totalPages = 0;
  totalElements = 0;

  // Profile pop-up
  showProfileModal = false;
  selectedUser: any = null;

  // Property pop-up
  showPropertyModal = false;
  selectedProperty: any = null;

  constructor(private feedbackService: FeedbackService) {}

  /** Loads the first page of feedback when the page opens. */
  ngOnInit(): void {
    this.loadFeedbacks();
  }

  /**
   * Loads the current page of feedback from GET /api/feedback/search with the
   * selected category, sentiment and dates ("All …" means no filter).
   */
  loadFeedbacks(): void {
    this.loading = true;

    this.feedbackService.searchFeedbacks(this.searchFilters, this.page, this.size).subscribe({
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

  /** Current filters as sent to the backend, without the "All …" entries. */
  get searchFilters(): Record<string, string> {
    return {
      category: this.selectedCategory === ALL_CATEGORIES ? '' : this.selectedCategory,
      sentiment: this.selectedSentiment === ALL_SENTIMENTS ? '' : this.selectedSentiment,
      ...this.dateRange
    };
  }

  /** A filter changed: go back to the first page and reload. */
  onFilterChange(): void {
    this.page = 0;
    this.loadFeedbacks();
  }

  /**
   * The date filter changed: keep the new dates and reload from page 1.
   * @param range the chosen dates, empty strings for "all time"
   */
  onDateRangeChange(range: DateRange): void {
    this.dateRange = range;
    this.onFilterChange();
  }

  /** Loads the next page, if there is one. */
  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadFeedbacks();
    }
  }

  /** Loads the previous page, if there is one. */
  previousPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadFeedbacks();
    }
  }

  /**
   * Row number across pages: row 1 of page 2 is 11 when the page size is 10.
   * @param index the row's position on the current page, from 0
   */
  rowNumber(index: number): number {
    return this.page * this.size + index + 1;
  }

  /**
   * Opens the profile pop-up for the feedback's author.
   * @param feedback the feedback whose author is shown
   */
  openProfile(feedback: Feedback): void {
    this.selectedUser = feedback.user || feedback.User || null;
    this.showProfileModal = true;
  }

  /** Closes the profile pop-up. */
  closeProfile(): void {
    this.showProfileModal = false;
    this.selectedUser = null;
  }

  /**
   * Opens the property pop-up. Feedback without a property is general
   * feedback; the pop-up then says so instead of showing made-up details.
   * @param feedback the feedback whose property is shown
   */
  openPropertyInfo(feedback: Feedback): void {
    this.selectedProperty = feedback.property || feedback.Property || null;
    this.showPropertyModal = true;
  }

  /** Closes the property pop-up. */
  closePropertyInfo(): void {
    this.showPropertyModal = false;
    this.selectedProperty = null;
  }

  /**
   * Name for the User column: username, then email, then "User #id".
   * @param feedback the row's feedback
   */
  getUserName(feedback: Feedback): string {
    const user: any = feedback.user || feedback.User;
    if (!user) {
      return 'Unknown user';
    }
    return user.username || user.email || 'User #' + (user.userId || '');
  }

  /**
   * Splits the comma-separated AI tags into a list for display.
   * @param aiTags tags such as "price,location"
   * @returns the tags without empty entries
   */
  parseTags(aiTags?: string): string[] {
    if (!aiTags) {
      return [];
    }
    return aiTags
      .split(',')
      .map(tag => tag.trim())
      .filter(tag => tag.length > 0);
  }
}
