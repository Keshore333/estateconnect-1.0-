import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

/** Query parameter the backend adds when Google sign-in fails, e.g. /login?oauthError=... */
const OAUTH_ERROR_PARAM = 'oauthError';

/**
 * Login page: email and password, or "Continue with Google".
 *
 * After a successful login the user goes to the admin or user home page,
 * depending on their role. If a Google sign-in failed, the backend sends the
 * user back here with an error message, which is shown at the top.
 */
@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {

  email = '';
  password = '';
  errorMessage = '';
  submitted = false;
  loading = false;

  emailRegex =
    /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

  constructor(
    private authService: AuthService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  /** Shows the Google sign-in error, if the backend sent one. */
  ngOnInit(): void {
    const oauthError = this.route.snapshot.queryParamMap.get(OAUTH_ERROR_PARAM);
    if (oauthError) {
      this.errorMessage = oauthError;
    }
  }

  /** Validates the form and logs in with email and password. */
  login(): void {

    this.submitted = true;
    this.errorMessage = '';
    this.email = this.email.trim();

    if (!this.email || !this.password) {
      return;
    }

    if (!this.emailRegex.test(this.email)) {
      return;
    }

    if (
      this.password.length < 8 ||
      this.password.length > 20
    ) {
      return;
    }

    this.loading = true;

    this.authService.login({
      email: this.email,
      password: this.password
    }).subscribe({
      next: () => {

        this.loading = false;

        const role =
          this.authService.getUserRole();

        if (
          role &&
          role.toLowerCase() === 'admin'
        ) {

          this.router.navigate([
            '/admin/home'
          ]);

        } else {

          this.router.navigate([
            '/user/home'
          ]);
        }
      },
      error: (err) => {

        this.loading = false;

        if (err?.error?.message) {

          this.errorMessage =
            err.error.message;

        } else {

          this.errorMessage =
            'Invalid Email or Password';
        }
      }
    });
  }

  /** Starts "Sign in with Google" (the browser leaves the app and comes back after Google). */
  continueWithGoogle(): void {
    this.errorMessage = '';
    this.authService.loginWithGoogle();
  }

  /** Opens the signup page. */
  goToSignup(): void {
    this.router.navigate(['/signup']);
  }
}