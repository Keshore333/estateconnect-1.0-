import { Injectable } from '@angular/core';
import {
  HttpRequest,
  HttpHandler,
  HttpEvent,
  HttpInterceptor
} from '@angular/common/http';
import { Observable } from 'rxjs';
import { AuthService } from '../services/auth.service';

/** Prefix the backend expects before the token in the Authorization header. */
const BEARER_PREFIX = 'Bearer ';

/**
 * Adds the logged-in user's JWT to every outgoing HTTP request.
 *
 * Angular passes each HttpClient request through this interceptor. If a
 * token is stored (the user is logged in), the request is cloned with an
 * `Authorization: Bearer <token>` header, which the backend's
 * JwtAuthenticationFilter reads to identify the user. Requests made
 * without a token (login, signup, forgot password) are sent unchanged.
 */
@Injectable()
export class JwtInterceptor implements HttpInterceptor {

  constructor(private authService: AuthService) {}

  /**
   * Attaches the Authorization header when a token exists.
   *
   * @param request the outgoing request
   * @param next    the next handler in the chain
   * @returns the stream of HTTP events for the (possibly modified) request
   */
  intercept(request: HttpRequest<unknown>, next: HttpHandler): Observable<HttpEvent<unknown>> {
    const token = this.authService.getToken();

    if (token) {
      request = request.clone({
        setHeaders: {
          Authorization: `${BEARER_PREFIX}${token}`
        }
      });
    }

    return next.handle(request);
  }
}
