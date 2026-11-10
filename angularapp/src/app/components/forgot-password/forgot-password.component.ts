import { Component } from '@angular/core';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-forgot-password',
  templateUrl: './forgot-password.component.html',
  // Reuse the login page styles so both pages look identical.
  styleUrls: [
    '../login/login.component.css',
    './forgot-password.component.css'
  ]
})
export class ForgotPasswordComponent {

  email = '';
  submitted = false;
  loading = false;
  successMessage = '';
  errorMessage = '';

  readonly emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;

  constructor(private readonly authService: AuthService) {}

  sendResetLink(): void {
    this.submitted = true;
    this.successMessage = '';
    this.errorMessage = '';

    this.email = (this.email || '').trim();
    if (!this.email || !this.emailRegex.test(this.email)) {
      return;
    }

    this.loading = true;

    this.authService.forgotPassword(this.email.trim()).subscribe({
      next: (response) => {
        this.loading = false;
        // Same message for every email: we never reveal whether an account exists.
        this.successMessage = response.message;
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage =
          err?.error?.message || 'Something went wrong. Please try again.';
      }
    });
  }
}
