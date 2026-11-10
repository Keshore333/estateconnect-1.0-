/**
 * One page of results as sent by a Spring Data paged endpoint
 * (the JSON form of org.springframework.data.domain.Page).
 */
export interface Page<T> {
  /** The rows of this page. */
  content: T[];
  /** Number of rows matching the filters, on all pages together. */
  totalElements: number;
  /** Number of pages. */
  totalPages: number;
  /** This page's number, starting at 0. */
  number: number;
  /** Requested page size. */
  size: number;
}
