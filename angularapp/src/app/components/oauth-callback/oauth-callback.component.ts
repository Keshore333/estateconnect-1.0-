import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';

import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-oauth-callback',
  templateUrl: './oauth-callback.component.html',
  styleUrls: ['./oauth-callback.component.css']
})
export class OAuthCallbackComponent implements OnInit {

  loading = true;
  errorMessage = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    const code =
      this.route.snapshot.queryParamMap.get('code');

    if (!code) {
      this.loading = false;
      this.errorMessage =
        'Google authentication could not be completed.';
      return;
    }

    this.authService
      .exchangeOAuthCode(code)
      .subscribe({
        next: (response) => {
          this.loading = false;

          this.authService
            .storeAuthenticationResponse(response);

          this.navigateByRole(
            response.userRole
          );
        },
        error: (error) => {
          this.loading = false;

          if (
            typeof error?.error?.message === 'string'
          ) {
            this.errorMessage =
              error.error.message;
          } else {
            this.errorMessage =
              'Google authentication could not be completed. Please try again.';
          }
        }
      });
  }

  retryGoogleLogin(): void {
    this.authService.loginWithGoogle();
  }

  goToLogin(): void {
    this.router.navigate(
      ['/login'],
      {
        replaceUrl: true
      }
    );
  }

  private navigateByRole(
    userRole: string
  ): void {

    const normalizedRole =
      userRole?.toUpperCase();

    if (normalizedRole === 'ADMIN') {
      this.router.navigate(
        ['/admin/home'],
        {
          replaceUrl: true
        }
      );

      return;
    }

    this.router.navigate(
      ['/user/home'],
      {
        replaceUrl: true
      }
    );
  }
}