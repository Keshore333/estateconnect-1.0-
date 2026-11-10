import { Component, OnInit } from '@angular/core';
import { AdminUserService } from '../../services/admin-user.service';
import { User } from '../../models/user.model';
import { RULES, outOfRange } from '../../shared/validation-rules';

@Component({
  selector: 'app-admin-add-admin',
  templateUrl: './admin-add-admin.component.html',
  styleUrls: ['./admin-add-admin.component.css']
})
export class AdminAddAdminComponent implements OnInit {
  
  newAdmin: User = this.emptyUser();
  confirmPassword = '';
  submitted = false;
  creating = false;
  createError = '';

  emailRegex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/;
  mobileRegex = /^[0-9]{10}$/;
  readonly rules = RULES;

  /** Username is filled in but too short/long or has characters that aren't allowed. */
  get usernameInvalid(): boolean {
    const name = this.newAdmin.username || '';
    return outOfRange(name, RULES.usernameMin, RULES.usernameMax)
      || (name.trim().length > 0 && !RULES.usernamePattern.test(name.trim()));
  }

  /** Length is fine but it lacks a letter or a number, or has spaces. */
  get passwordTooWeak(): boolean {
    const pw = this.newAdmin.password || '';
    return pw.length >= RULES.passwordMin && pw.length <= RULES.passwordMax && !RULES.passwordPattern.test(pw);
  }

  
  admins: User[] = [];
  regularUsers: User[] = [];
  loadError = '';

  
  selectedUserId: number | null = null;
  promoteError = '';
  showPromoteModal = false;
  promoting = false;

    
    searchTerm = '';

    
    get searchResults(): User[] {
      const term = this.searchTerm.trim().toLowerCase();
      if (!term) return [];
      return this.regularUsers
        .filter(u =>
          (u.username || '').toLowerCase().includes(term) ||
          (u.email || '').toLowerCase().includes(term))
        .slice(0, 8);
    }
  
    selectUser(user: User): void {
      this.selectedUserId = user.userId ?? null;
      this.searchTerm = '';
      this.promoteError = '';
    }
  
    clearSelection(): void {
      this.selectedUserId = null;
    }
  
  showSuccessModal = false;
  successMessage = '';

  constructor(private adminUserService: AdminUserService) {}

  ngOnInit(): void {
    this.loadUsers();
  }

  loadUsers(): void {
    this.loadError = '';
    this.adminUserService.getAllUsers().subscribe({
      next: (users) => {
        const all = users || [];
        this.admins = all.filter(u => (u.userRole || '').toLowerCase() === 'admin');
        this.regularUsers = all.filter(u => (u.userRole || '').toLowerCase() !== 'admin');
      },
      error: () => {
        this.loadError = 'Could not load users. Please try again.';
      }
    });
  }

  createAdmin(): void {
    this.submitted = true;
    this.createError = '';

    const u = this.newAdmin;
    u.username = (u.username || '').trim();
    u.email = (u.email || '').trim();
    u.mobileNumber = (u.mobileNumber || '').trim();
    if (!u.username || !u.email || !u.mobileNumber || !u.password || !this.confirmPassword) return;
    if (this.usernameInvalid) return;
    if (!this.emailRegex.test(u.email)) return;
    if (!this.mobileRegex.test(u.mobileNumber)) return;
    if (u.password.length < 8 || u.password.length > 20) return;
    if (this.passwordTooWeak) return;
    if (u.password !== this.confirmPassword) return;

    this.creating = true;
    this.adminUserService.createAdmin({ ...u, userRole: 'ADMIN' }).subscribe({
      next: () => {
        this.creating = false;
        this.successMessage = `${u.username} has been added as an admin.`;
        this.showSuccessModal = true;
        this.resetForm();
        this.loadUsers();
      },
      error: (err) => {
        this.creating = false;
        this.createError = err?.error?.message || 'Failed to create admin. Please try again.';
      }
    });
  }

  openPromoteModal(): void {
    this.promoteError = '';
    if (!this.selectedUserId) {
      this.promoteError = 'Please select a user to promote.';
      return;
    }
    this.showPromoteModal = true;
  }

  cancelPromote(): void {
    this.showPromoteModal = false;
  }

  confirmPromote(): void {
    if (!this.selectedUserId) return;
    const user = this.regularUsers.find(x => x.userId === this.selectedUserId);

    this.promoting = true;
    this.adminUserService.promoteToAdmin(this.selectedUserId).subscribe({
      next: () => {
        this.promoting = false;
        this.showPromoteModal = false;
        this.successMessage = `${user?.username || 'User'} is now an admin. They must log out and log in again to get admin access.`;
        this.showSuccessModal = true;
        this.selectedUserId = null;
        this.searchTerm = '';
        this.loadUsers();
      },
      error: (err) => {
        this.promoting = false;
        this.showPromoteModal = false;
        this.promoteError = err?.error?.message || 'Failed to promote user. Please try again.';
      }
    });
  }

  selectedUserName(): string {
    const user = this.regularUsers.find(x => x.userId === this.selectedUserId);
    return user ? `${user.username} (${user.email})` : '';
  }

  closeSuccessModal(): void {
    this.showSuccessModal = false;
  }

  private resetForm(): void {
    this.newAdmin = this.emptyUser();
    this.confirmPassword = '';
    this.submitted = false;
  }

  private emptyUser(): User {
    return { username: '', email: '', mobileNumber: '', password: '', userRole: 'ADMIN' };
  }
}