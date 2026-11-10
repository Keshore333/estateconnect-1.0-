import { PROPERTY_STATUSES, PROPERTY_TYPES } from './property.constants';

/**
 * Validation rules shared by every form.
 *
 * They mirror the backend's ValidationRules.java exactly, so the browser
 * rejects the same input the server would reject (the server still checks
 * everything, because the browser can be bypassed).
 */
export const RULES = {
  usernameMin: 3,
  usernameMax: 50,
  usernamePattern: /^[A-Za-z0-9_ ]+$/,

  emailMax: 100,
  emailPattern: /^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/,

  passwordMin: 8,
  passwordMax: 20,
  /** At least one letter and one digit, no spaces. */
  passwordPattern: /^(?=.*[A-Za-z])(?=.*\d)\S+$/,

  mobilePattern: /^[0-9]{10}$/,

  titleMin: 3,
  titleMax: 100,
  descriptionMin: 10,
  descriptionMax: 2000,
  locationMin: 2,
  locationMax: 100,
  priceMax: 10000000000,

  messageMin: 10,
  textMax: 255,
  contactMin: 5,
  adminResponseMin: 5,
  feedbackMin: 5,
  /** Must contain an email address or a 10-digit phone number. */
  contactPattern: /([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}|(^|\D)\d{10}(\D|$))/
} as const;

/** Length after trimming spaces; null and undefined count as 0. */
export function trimmedLength(value: string | null | undefined): number {
  return (value ?? '').trim().length;
}

/** True when the trimmed text is outside [min, max]. Empty text is not "out of range" (that is the required check). */
export function outOfRange(value: string | null | undefined, min: number, max: number): boolean {
  const length = trimmedLength(value);
  return length > 0 && (length < min || length > max);
}

/** Today's date as yyyy-MM-dd in the user's local time zone. */
export function todayIso(): string {
  const now = new Date();
  const local = new Date(now.getTime() - now.getTimezoneOffset() * 60000);
  return local.toISOString().split('T')[0];
}

/** Shape shared by the add and edit property forms. */
export interface PropertyFields {
  title: string;
  description: string;
  location: string;
  price: number;
  type: string;
  status: string;
}


/**
 * Format/length problems for a property, one message per field.
 * "Required" messages are shown separately by each form, so an empty
 * field gets no entry here.
 */
export function propertyFieldErrors(p: PropertyFields): Partial<Record<keyof PropertyFields, string>> {
  const errors: Partial<Record<keyof PropertyFields, string>> = {};

  if (outOfRange(p.title, RULES.titleMin, RULES.titleMax)) {
    errors.title = `Title must be between ${RULES.titleMin} and ${RULES.titleMax} characters`;
  }
  if (outOfRange(p.description, RULES.descriptionMin, RULES.descriptionMax)) {
    errors.description = `Description must be between ${RULES.descriptionMin} and ${RULES.descriptionMax} characters`;
  }
  if (outOfRange(p.location, RULES.locationMin, RULES.locationMax)) {
    errors.location = `Location must be between ${RULES.locationMin} and ${RULES.locationMax} characters`;
  }
  if (p.price > RULES.priceMax) {
    errors.price = 'Price is too large';
  }
  if (!PROPERTY_TYPES.includes(p.type)) {
    errors.type = 'Please select a type';
  }
  if (!PROPERTY_STATUSES.includes(p.status)) {
    errors.status = 'Please select a status';
  }
  return errors;
}

/** Trims the text fields in place before sending. */
export function trimProperty(p: PropertyFields): void {
  p.title = (p.title || '').trim();
  p.description = (p.description || '').trim();
  p.location = (p.location || '').trim();
}
