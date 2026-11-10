import { Property } from '../models/property.model';

/**
 * Fixed values used by the property pages.
 *
 * Type and status are enums so a typo is a compile error instead of a
 * silent bug. The values must match the backend's ValidationRules
 * (PROPERTY_TYPE_PATTERN, PROPERTY_STATUS_PATTERN).
 */

/** Kinds of property. */
export enum PropertyType {
  Residential = 'Residential',
  Commercial = 'Commercial'
}

/** Whether a property can still be bought. */
export enum PropertyStatus {
  Available = 'Available',
  Sold = 'Sold'
}

/** Every type, in the order shown in dropdowns. */
export const PROPERTY_TYPES: readonly string[] = Object.values(PropertyType);

/** Every status, in the order shown in dropdowns. */
export const PROPERTY_STATUSES: readonly string[] = Object.values(PropertyStatus);

/** Type dropdown entry meaning "no filter". */
export const ALL_TYPES = 'All Types';

/** Rows per page in the property lists. */
export const PROPERTY_PAGE_SIZE = 10;

/** Routes the property pages navigate to. */
export const ADMIN_EDIT_PROPERTY_ROUTE = '/admin/edit-property';
export const ADMIN_VIEW_PROPERTIES_ROUTE = '/admin/view-properties';
export const USER_ADD_INQUIRY_ROUTE = '/user/add-inquiry';

/**
 * A blank property for the add and edit forms.
 * @returns a new object each time, so forms never share state
 */
export function emptyProperty(): Property {
  return {
    title: '',
    description: '',
    location: '',
    price: 0,
    type: PropertyType.Residential,
    status: PropertyStatus.Available
  };
}
