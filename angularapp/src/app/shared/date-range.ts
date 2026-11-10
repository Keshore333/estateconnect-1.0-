import { todayIso } from './validation-rules';

/**
 * A date range sent to the backend as ?fromDate=yyyy-MM-dd&toDate=yyyy-MM-dd.
 * An empty string means "no limit" on that side.
 */
export interface DateRange {
  fromDate: string;
  toDate: string;
}

/** No date filter. */
export const NO_DATE_RANGE: DateRange = { fromDate: '', toDate: '' };

/** Choices of the date dropdown. "custom" shows two date pickers. */
export type DatePreset = 'all' | 'today' | 'last3' | 'last7' | 'last30' | 'custom';

export const DATE_PRESETS: ReadonlyArray<{ value: DatePreset; label: string }> = [
  { value: 'all', label: 'All time' },
  { value: 'today', label: 'Today' },
  { value: 'last3', label: 'Last 3 days' },
  { value: 'last7', label: 'Last 7 days' },
  { value: 'last30', label: 'Last 30 days' },
  { value: 'custom', label: 'Custom range' }
];

/** How many days each preset covers, today included. */
const PRESET_DAYS: Partial<Record<DatePreset, number>> = { today: 1, last3: 3, last7: 7, last30: 30 };

/**
 * The date N-1 days before today, as yyyy-MM-dd in the user's time zone,
 * so that "Last 7 days" means today plus the 6 days before it.
 */
function daysAgoIso(days: number): string {
  const date = new Date();
  date.setDate(date.getDate() - (days - 1));
  const local = new Date(date.getTime() - date.getTimezoneOffset() * 60000);
  return local.toISOString().split('T')[0];
}

/**
 * Turns a preset into the dates the backend expects.
 * @param preset the chosen option; "all" and "custom" give no range
 * @returns e.g. { fromDate: '2026-10-06', toDate: '2026-10-12' } for "Last 7 days" on 12 Oct
 */
export function rangeForPreset(preset: DatePreset): DateRange {
  const days = PRESET_DAYS[preset];
  if (!days) {
    return NO_DATE_RANGE;
  }
  return { fromDate: daysAgoIso(days), toDate: todayIso() };
}
