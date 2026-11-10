import { Component } from '@angular/core';
import { Router } from '@angular/router';

import { User } from '../../models/user.model';
import { AuthService } from '../../services/auth.service';
import { RULES } from '../../shared/validation-rules';

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent {

  user: User = {
    username: '',
    email: '',
    mobileNumber: '',
    password: ''
  };

  confirmPassword = '';
  submitted = false;
  loading = false;
  errorMessage = '';
  showSuccessModal = false;

  readonly usernameRegex =
    /^[A-Za-z0-9_ ]{3,50}$/;

  readonly emailRegex =
    /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

  readonly mobileRegex =
    /^[0-9]{10}$/;

  readonly passwordRegex = RULES.passwordPattern;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  signup(): void {
    this.submitted = true;
    this.errorMessage = '';
    this.user.username = (this.user.username || '').trim();
    this.user.email = (this.user.email || '').trim();
    this.user.mobileNumber = (this.user.mobileNumber || '').trim();

    if (
      !this.user.username ||
      !this.user.email ||
      !this.user.mobileNumber ||
      !this.user.password ||
      !this.confirmPassword
    ) {
      return;
    }

    if (!this.usernameRegex.test(this.user.username)) {
      return;
    }

    if (!this.emailRegex.test(this.user.email)) {
      return;
    }

    if (!this.mobileRegex.test(this.user.mobileNumber)) {
      return;
    }

    if (
      this.user.password.length < 8 ||
      this.user.password.length > 20
    ) {
      return;
    }

    if (!this.passwordRegex.test(this.user.password)) {
      return;
    }

    if (this.user.password !== this.confirmPassword) {
      return;
    }

    this.loading = true;

    this.authService.register(this.user).subscribe({
      next: () => {
        this.loading = false;
        this.showSuccessModal = true;
      },
      error: (error) => {
        this.loading = false;

        if (typeof error?.error?.message === 'string') {
          this.errorMessage = error.error.message;
        } else {
          this.errorMessage =
            'Registration failed. Please try again.';
        }
      }
    });
  }

  /**
   * Starts Google sign-in. The browser leaves the app and goes to the
   * backend's /oauth2/authorization/google; after Google approves, the
   * backend redirects to /oauth-callback with a one-time code.
   */
  continueWithGoogle(): void {
    this.errorMessage = '';
    this.authService.loginWithGoogle();
  }

  onModalOk(): void {
    this.showSuccessModal = false;
    this.router.navigate(['/login']);
  }

  goToLogin(): void {
    this.router.navigate(['/login']);
  }
}