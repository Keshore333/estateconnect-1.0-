import { API_BASE_URL } from '../shared/api.config';
import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';

import {
  BehaviorSubject,
  Observable,
  tap
} from 'rxjs';

import { User } from '../models/user.model';
import { Login } from '../models/login.model';

export interface AuthenticationResponse {
  token: string;
  userId: number;
  username: string;
  email: string;
  userRole: string;
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {


  public apiUrl = API_BASE_URL;


  private readonly userRoleSubject =
    new BehaviorSubject<string | null>(
      this.getUserRole()
    );

  public readonly userRole$ =
    this.userRoleSubject.asObservable();

  private readonly userIdSubject =
    new BehaviorSubject<number | null>(
      this.getUserId()
    );

  public readonly userId$ =
    this.userIdSubject.asObservable();

  private readonly usernameSubject =
    new BehaviorSubject<string | null>(
      this.getUsername()
    );

  public readonly username$ =
    this.usernameSubject.asObservable();

  private readonly loggedInSubject =
    new BehaviorSubject<boolean>(
      this.isLoggedIn()
    );

  public readonly isLoggedIn$ =
    this.loggedInSubject.asObservable();

  constructor(
    private readonly http: HttpClient,
    private readonly router: Router
  ) {}

  register(user: User): Observable<User> {
    return this.http.post<User>(
      `${this.apiUrl}/api/register`,
      user
    );
  }

  login(
    loginRequest: Login
  ): Observable<AuthenticationResponse> {

    return this.http.post<AuthenticationResponse>(
      `${this.apiUrl}/api/login`,
      loginRequest
    ).pipe(
      tap((response) => {
        this.storeAuthenticationResponse(
          response
        );
      })
    );
  }

  loginWithGoogle(): void {
    window.location.href =
      `${this.apiUrl}/oauth2/authorization/google`;
  }

  exchangeOAuthCode(
    code: string
  ): Observable<AuthenticationResponse> {

    return this.http.post<AuthenticationResponse>(
      `${this.apiUrl}/api/oauth/exchange`,
      {
        code
      }
    );
  }

  storeAuthenticationResponse(
    response: AuthenticationResponse
  ): void {

    if (!response || !response.token) {
      return;
    }

    localStorage.setItem(
      'token',
      response.token
    );

    localStorage.setItem(
      'jwtToken',
      response.token
    );

    if (response.userRole) {
      localStorage.setItem(
        'userRole',
        response.userRole
      );

      localStorage.setItem(
        'role',
        response.userRole
      );

      this.userRoleSubject.next(
        response.userRole
      );
    }

    if (
      response.userId !== undefined &&
      response.userId !== null
    ) {
      localStorage.setItem(
        'userId',
        response.userId.toString()
      );

      this.userIdSubject.next(
        Number(response.userId)
      );
    }

    if (response.username) {
      localStorage.setItem(
        'username',
        response.username
      );

      this.usernameSubject.next(
        response.username
      );
    }

    this.loggedInSubject.next(true);
  }

  logout(): void {
    this.clearAuthentication();

    this.router.navigate(
      ['/login'],
      {
        replaceUrl: true
      }
    );
  }

  clearAuthentication(): void {
    localStorage.removeItem('token');
    localStorage.removeItem('jwtToken');
    localStorage.removeItem('userRole');
    localStorage.removeItem('role');
    localStorage.removeItem('userId');
    localStorage.removeItem('username');

    this.userRoleSubject.next(null);
    this.userIdSubject.next(null);
    this.usernameSubject.next(null);
    this.loggedInSubject.next(false);
  }

  isLoggedIn(): boolean {
    return Boolean(this.getToken());
  }

  getToken(): string | null {
    return (
      localStorage.getItem('token') ||
      localStorage.getItem('jwtToken')
    );
  }

  getUserRole(): string | null {
    return (
      localStorage.getItem('userRole') ||
      localStorage.getItem('role')
    );
  }

  getUserId(): number | null {
    const storedUserId =
      localStorage.getItem('userId');

    if (!storedUserId) {
      return null;
    }

    const userId = Number(storedUserId);

    return Number.isNaN(userId)
      ? null
      : userId;
  }

  getUsername(): string | null {
    return localStorage.getItem(
      'username'
    );
  }

  // Step 1: ask the backend to create a reset link for this email.
  // The backend answers with the same message whether or not the email exists.
  forgotPassword(email: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(
      `${this.apiUrl}/api/forgot-password`,
      { email }
    );
  }

  // Step 2: send the token from the link together with the new password.
  resetPassword(token: string, newPassword: string): Observable<{ message: string }> {
    return this.http.post<{ message: string }>(
      `${this.apiUrl}/api/reset-password`,
      { token, newPassword }
    );
  }
}
