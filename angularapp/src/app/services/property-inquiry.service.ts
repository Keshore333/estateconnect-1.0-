import { API_BASE_URL } from '../shared/api.config';
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { PropertyInquiry } from '../models/property-inquiry.model';
import { Page } from '../models/page.model';

/** Base path of the inquiry API. */
const INQUIRIES_PATH = '/api/inquiries';

/**
 * All HTTP calls for property inquiries.
 *
 * Every method returns an Observable; nothing is sent until a component
 * subscribes. The JWT is added by JwtInterceptor, so no method sets
 * headers itself. Lists come back in the workflow order chosen by the
 * backend: Pending, Resolved, Closed; High, Medium, Low inside each.
 */
@Injectable({
  providedIn: 'root'
})
export class PropertyInquiryService {

  public apiUrl = API_BASE_URL;

  constructor(private http: HttpClient) {}

  /** Sends a new inquiry (POST). The backend sets the user from the login token. */
  addInquiry(inquiry: PropertyInquiry): Observable<PropertyInquiry> {
    return this.http.post<PropertyInquiry>(`${this.apiUrl}${INQUIRIES_PATH}`, inquiry);
  }

  /** Updates an inquiry, e.g. its status or the admin's response (PUT). */
  updateInquiry(inquiryId: number, inquiry: PropertyInquiry): Observable<PropertyInquiry> {
    return this.http.put<PropertyInquiry>(`${this.apiUrl}${INQUIRIES_PATH}/${inquiryId}`, inquiry);
  }

  /** Deletes an inquiry. */
  deleteInquiry(inquiryId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${INQUIRIES_PATH}/${inquiryId}`);
  }

  /**
   * Loads one page of all inquiries (admin). Empty filters are not sent.
   * @param filters keyword, status, priority and the inquiry date range
   * @param page    page number, starting at 0
   * @param size    page size
   */
  searchInquiries(filters: InquiryFilters, page: number, size: number): Observable<Page<PropertyInquiry>> {
    const params = withFilters(new HttpParams().set('page', page).set('size', size), filters);
    return this.http.get<Page<PropertyInquiry>>(`${this.apiUrl}${INQUIRIES_PATH}/search`, { params });
  }

  /**
   * Loads one page of a user's inquiries ("My Inquiries").
   * @param userId  the user's id
   * @param keyword text to search for, or ''
   * @param page    page number, starting at 0
   * @param size    page size
   */
  searchUserInquiries(userId: number, keyword: string, page: number, size: number): Observable<Page<PropertyInquiry>> {
    const params = withFilters(new HttpParams().set('page', page).set('size', size), { keyword });
    return this.http.get<Page<PropertyInquiry>>(`${this.apiUrl}${INQUIRIES_PATH}/user/${userId}/search`, { params });
  }
}

/** Filters of the admin inquiry list; '' means "no filter". */
export interface InquiryFilters {
  keyword?: string;
  status?: string;
  priority?: string;
  fromDate?: string;
  toDate?: string;
}

/** Adds every non-empty filter to the query parameters (HttpParams also URL-encodes them). */
function withFilters(params: HttpParams, filters: InquiryFilters): HttpParams {
  for (const [name, value] of Object.entries(filters)) {
    const text = (value ?? '').trim();
    if (text) {
      params = params.set(name, text);
    }
  }
  return params;
}
