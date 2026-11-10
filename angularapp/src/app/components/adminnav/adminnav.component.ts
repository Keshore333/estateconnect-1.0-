import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';

/** Shown in the navbar badge until the real username and role are known. */
const DEFAULT_ADMIN_LABEL = 'Admin';

/**
 * Navigation bar shown on every admin page.
 *
 * Shows the logged-in admin's name and role, links to the admin pages, and a
 * logout button that asks for confirmation before clearing the session.
 */
@Component({
  selector: 'app-adminnav',
  templateUrl: './adminnav.component.html',
  styleUrls: ['./adminnav.component.css']
})
export class AdminnavComponent implements OnInit {
  username = DEFAULT_ADMIN_LABEL;
  role = DEFAULT_ADMIN_LABEL;
  showLogoutModal = false;

  constructor(private authService: AuthService) {}

  /**
   * Reads the stored username and role, then keeps them updated if they
   * change (for example after logging in as a different user).
   */
  ngOnInit(): void {
    this.username = this.authService.getUsername() || DEFAULT_ADMIN_LABEL;
    this.role = this.authService.getUserRole() || DEFAULT_ADMIN_LABEL;

    this.authService.username$.subscribe((name) => {
      if (name) this.username = name;
    });
    this.authService.userRole$.subscribe((r) => {
      if (r) this.role = r;
    });
  }

  /** Opens the "Are you sure you want to logout?" pop-up. */
  openLogoutModal(): void {
    this.showLogoutModal = true;
  }

  /** Closes the logout pop-up without logging out. */
  cancelLogout(): void {
    this.showLogoutModal = false;
  }

  /** Closes the pop-up and logs out (clears the token and goes to login). */
  confirmLogout(): void {
    this.showLogoutModal = false;
    this.authService.logout();
  }
}
