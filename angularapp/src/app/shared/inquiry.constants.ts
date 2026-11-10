/**
 * Fixed values used by the inquiry pages, kept in one place so the
 * components and templates never repeat hard-coded strings.
 */

/** Inquiry statuses, in the order shown in dropdowns. Must match the backend. */
export const INQUIRY_STATUSES = ['Pending', 'Resolved', 'Closed'] as const;

/** Inquiry priorities, lowest first. Must match the backend. */
export const INQUIRY_PRIORITIES = ['Low', 'Medium', 'High'] as const;

export const STATUS_PENDING = 'Pending';
export const STATUS_RESOLVED = 'Resolved';
export const PRIORITY_HIGH = 'High';
export const PRIORITY_MEDIUM = 'Medium';
export const DEFAULT_PRIORITY = PRIORITY_MEDIUM;

/** Shown when an inquiry has no admin response yet. */
export const NO_RESPONSE_LABEL = 'No response yet';

/** Dropdown entries meaning "no filter". */
export const ALL_STATUSES = 'All Statuses';
export const ALL_PRIORITIES = 'All Priorities';

/**
 * Page size of the inquiry lists. The order is fixed by the backend:
 * Pending, Resolved, Closed; High, Medium, Low inside each; newest first.
 */
export const INQUIRY_PAGE_SIZE = 10;

/** Where the user goes after sending an inquiry. */
export const USER_PROPERTIES_ROUTE = '/user/view-properties';

/** Labels used when a related user or property is missing. */
export const FALLBACK_USER_LABEL = 'User #';
export const FALLBACK_PROPERTY_LABEL = 'Property #';
export const DEFAULT_PROPERTY_LABEL = 'Property';
