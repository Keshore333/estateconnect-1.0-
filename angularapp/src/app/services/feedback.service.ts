import { API_BASE_URL } from '../shared/api.config';
import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Feedback } from '../models/feedback.model';
import { Page } from '../models/page.model';

/** Base path of the feedback API. */
const FEEDBACK_PATH = '/api/feedback';

/**
 * All HTTP calls for feedback.
 *
 * Every method returns an Observable; nothing is sent until a component
 * subscribes. The JWT is added by JwtInterceptor, so no method sets
 * headers itself. Lists come back newest first (sorted by the backend).
 */
@Injectable({
  providedIn: 'root'
})
export class FeedbackService {

  public apiUrl = API_BASE_URL;

  constructor(private http: HttpClient) {}

  /** Sends new feedback (POST). The backend sets the user from the login token. */
  sendFeedback(feedback: Feedback): Observable<Feedback> {
    return this.http.post<Feedback>(`${this.apiUrl}${FEEDBACK_PATH}`, feedback);
  }

  /** Deletes one feedback. */
  deleteFeedback(feedbackId: number): Observable<void> {
    return this.http.delete<void>(`${this.apiUrl}${FEEDBACK_PATH}/${feedbackId}`);
  }

  /**
   * Loads one page of all feedback (admin). Empty filters are not sent.
   * @param filters keyword, category, sentiment and the feedback date range
   * @param page    page number, starting at 0
   * @param size    page size
   */
  searchFeedbacks(filters: FeedbackFilters, page: number, size: number): Observable<Page<Feedback>> {
    const params = withFilters(new HttpParams().set('page', page).set('size', size), filters);
    return this.http.get<Page<Feedback>>(`${this.apiUrl}${FEEDBACK_PATH}/search`, { params });
  }

  /**
   * Loads one page of a user's feedback ("My Feedback").
   * @param userId  the user's id
   * @param keyword text to search for, or ''
   * @param page    page number, starting at 0
   * @param size    page size
   */
  searchUserFeedbacks(userId: number, keyword: string, page: number, size: number): Observable<Page<Feedback>> {
    const params = withFilters(new HttpParams().set('page', page).set('size', size), { keyword });
    return this.http.get<Page<Feedback>>(`${this.apiUrl}${FEEDBACK_PATH}/user/${userId}/search`, { params });
  }
}

/** Filters of the admin feedback list; '' means "no filter". */
export interface FeedbackFilters {
  keyword?: string;
  category?: string;
  sentiment?: string;
  fromDate?: string;
  toDate?: string;
}

/** Adds every non-empty filter to the query parameters (HttpParams also URL-encodes them). */
function withFilters(params: HttpParams, filters: FeedbackFilters): HttpParams {
  for (const [name, value] of Object.entries(filters)) {
    const text = (value ?? '').trim();
    if (text) {
      params = params.set(name, text);
    }
  }
  return params;
}
