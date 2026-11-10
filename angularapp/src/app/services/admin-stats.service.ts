import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from './auth.service';
import { AdminStats } from '../models/admin-stats.model';

/**
 * Loads the Control Panel numbers. The backend counts them in the database,
 * so the page no longer downloads every property, inquiry and feedback.
 *
 * Reuses the backend address from AuthService, so this service has no URL of
 * its own to configure. The JWT is added by JwtInterceptor.
 */
@Injectable({
  providedIn: 'root'
})
export class AdminStatsService {

  constructor(private http: HttpClient, private authService: AuthService) {}

  /** GET /api/admin/stats (admin only). */
  getStats(): Observable<AdminStats> {
    return this.http.get<AdminStats>(`${this.authService.apiUrl}/api/admin/stats`);
  }
}
