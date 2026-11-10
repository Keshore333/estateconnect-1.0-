import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { RULES } from '../../shared/validation-rules';

@Component({
  selector: 'app-reset-password',
  templateUrl: './reset-password.component.html',
  // Reuse login styles plus the success/hint styles from forgot-password.
  styleUrls: [
    '../login/login.component.css',
    '../forgot-password/forgot-password.component.css'
  ]
})
export class ResetPasswordComponent implements OnInit {

  token = '';
  newPassword = '';
  confirmPassword = '';
  submitted = false;
  loading = false;
  successMessage = '';
  errorMessage = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly authService: AuthService
  ) {}

  ngOnInit(): void {
    // The link looks like /reset-password?token=XXXX
    this.token = this.route.snapshot.queryParamMap.get('token') || '';

    if (!this.token) {
      this.errorMessage =
        'This reset link is invalid. Please request a new one.';
    }
  }

  get passwordLengthInvalid(): boolean {
    return this.newPassword.length < 8 || this.newPassword.length > 20;
  }

  /** Length is fine but it lacks a letter or a number, or has spaces. */
  get passwordTooWeak(): boolean {
    return !this.passwordLengthInvalid && !RULES.passwordPattern.test(this.newPassword);
  }

  get passwordsDoNotMatch(): boolean {
    return this.newPassword !== this.confirmPassword;
  }

  resetPassword(): void {
    this.submitted = true;
    this.errorMessage = '';

    if (!this.token || this.passwordLengthInvalid || this.passwordTooWeak || this.passwordsDoNotMatch) {
      return;
    }

    this.loading = true;

    this.authService.resetPassword(this.token, this.newPassword).subscribe({
      next: (response) => {
        this.loading = false;
        this.successMessage = response.message;
        // Clear the passwords from memory once they are no longer needed.
        this.newPassword = '';
        this.confirmPassword = '';
      },
      error: (err) => {
        this.loading = false;
        this.errorMessage =
          err?.error?.message || 'Could not reset the password. Please try again.';
      }
    });
  }

  goToLogin(): void {
    this.router.navigate(['/login']);
  }
}
