import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { ALL_TYPES } from '../shared/property.constants';
import { ALL_PRIORITIES, ALL_STATUSES } from '../shared/inquiry.constants';

/** What can be exported; each maps to GET /api/export/<entity>. */
export type ExportEntity = 'properties' | 'inquiries' | 'feedback';

/** Filter values sent to the export endpoint, e.g. { keyword: 'villa', type: 'Residential' }. */
export type ExportFilters = Record<string, string | null | undefined>;

/**
 * Dropdown entries that mean "no filter". They are not sent to the backend,
 * so the export applies only the filters the admin actually chose.
 */
const NO_FILTER_LABELS = [ALL_TYPES, ALL_STATUSES, ALL_PRIORITIES, 'All Categories', 'All Sentiments'];

/**
 * Downloads the admin Excel (.xlsx) exports.
 *
 * Reuses the backend address from AuthService, so this service has no URL of
 * its own to configure. The JWT is added by JwtInterceptor like on every
 * other request.
 */
@Injectable({
  providedIn: 'root'
})
export class ExportService {

  constructor(private http: HttpClient, private authService: AuthService) {}

  /**
   * Fetches the Excel file for one entity with the given filters.
   * @param entity  properties, inquiries or feedback
   * @param filters the page's current filter values
   * @returns the file contents
   */
  exportExcel(entity: ExportEntity, filters: ExportFilters = {}): Observable<Blob> {
    let params = new HttpParams();
    for (const [name, value] of Object.entries(filters)) {
      const text = (value ?? '').trim();
      if (text && !NO_FILTER_LABELS.includes(text)) {
        params = params.set(name, text);
      }
    }
    return this.http.get(`${this.authService.apiUrl}/api/export/${entity}`, {
      params,
      responseType: 'blob'
    });
  }
}
