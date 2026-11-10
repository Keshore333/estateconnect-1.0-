import { API_BASE_URL } from '../shared/api.config';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';

// The Authorization header is added automatically by JwtInterceptor.
@Injectable({
  providedIn: 'root'
})
export class AdminUserService {

  public apiUrl = API_BASE_URL;


  constructor(private http: HttpClient) {}

  getAllUsers(): Observable<User[]> {
    return this.http.get<User[]>(`${this.apiUrl}/api/admin/users`);
  }

  createAdmin(user: User): Observable<User> {
    return this.http.post<User>(`${this.apiUrl}/api/admin/users`, user);
  }

  promoteToAdmin(userId: number): Observable<User> {
    return this.http.patch<User>(`${this.apiUrl}/api/admin/users/${userId}/promote`, {});
  }
}