import { Component, EventEmitter, Output } from '@angular/core';
import { DATE_PRESETS, DatePreset, DateRange, NO_DATE_RANGE, rangeForPreset } from '../../shared/date-range';
import { todayIso } from '../../shared/validation-rules';

/**
 * Date filter for the admin lists: a dropdown with All time, Today, Last 3 /
 * 7 / 30 days and Custom range. Custom range shows a From and a To date picker.
 *
 * Usage: <app-date-range-filter (rangeChange)="onDateRangeChange($event)">
 *
 * It only works out the two dates; the page sends them to the backend, which
 * does the filtering, so paging and the Excel export see the same rows.
 */
@Component({
  selector: 'app-date-range-filter',
  templateUrl: './date-range-filter.component.html',
  styleUrls: ['./date-range-filter.component.css']
})
export class DateRangeFilterComponent {
  /** Emitted with the new dates whenever the choice changes and is valid. */
  @Output() rangeChange = new EventEmitter<DateRange>();

  readonly presets = DATE_PRESETS;
  /** Latest date the pickers allow: no future dates. */
  readonly today = todayIso();

  preset: DatePreset = 'all';
  customFrom = '';
  customTo = '';
  errorMessage = '';

  /** True when the two date pickers should be shown. */
  get isCustom(): boolean {
    return this.preset === 'custom';
  }

  /** A preset was chosen: emit its dates right away (Custom waits for the pickers). */
  onPresetChange(): void {
    this.errorMessage = '';
    if (this.isCustom) {
      this.onCustomChange();
      return;
    }
    this.rangeChange.emit(rangeForPreset(this.preset));
  }

  /**
   * A custom date was picked. Either side may be empty ("from" only means
   * "on or after"). Emits nothing while From is after To.
   */
  onCustomChange(): void {
    if (this.customFrom && this.customTo && this.customFrom > this.customTo) {
      this.errorMessage = 'From date must be on or before To date';
      return;
    }
    this.errorMessage = '';
    this.rangeChange.emit({ fromDate: this.customFrom, toDate: this.customTo });
  }

  /** Back to "All time" (used by the page's reset, if any). */
  clear(): void {
    this.preset = 'all';
    this.customFrom = '';
    this.customTo = '';
    this.errorMessage = '';
    this.rangeChange.emit(NO_DATE_RANGE);
  }
}
