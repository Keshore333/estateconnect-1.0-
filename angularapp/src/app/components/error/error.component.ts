import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Location } from '@angular/common';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-error',
  templateUrl: './error.component.html',
  styleUrls: ['./error.component.css']
})
export class ErrorComponent implements OnInit {
  statusCode: string = '500';
  errorMessage: string = "We're sorry, but an error occurred. Please try again later.";

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private location: Location,
    private authService: AuthService
  ) {}

  ngOnInit(): void {
    this.route.queryParams.subscribe(params => {
      if (params['status']) {
        this.statusCode = params['status'];
        this.setCustomMessage(this.statusCode);
      }
    });
  }

  setCustomMessage(status: string): void {
    switch (status) {
      case '400':
        this.errorMessage = 'Bad Request. The request could not be understood.';
        break;
      case '401':
        this.errorMessage = 'Unauthorized. Please login to access this resource.';
        break;
      case '403':
        this.errorMessage = 'Access Denied. You do not have permission to view this page.';
        break;
      case '404':
        this.errorMessage = 'Page Not Found. The requested resource does not exist.';
        break;
      case '409':
        this.errorMessage = 'Conflict. The requested operation resulted in a conflict.';
        break;
      case '500':
        this.errorMessage = "We're sorry, but an error occurred. Please try again later.";
        break;
      default:
        this.errorMessage = "We're sorry, but an error occurred. Please try again later.";
    }
  }

  goBack(): void {
    this.location.back();
  }

  goHome(): void {
    if (this.authService.isLoggedIn()) {
      const role = this.authService.getUserRole();
      if (role === 'Admin') {
        this.router.navigate(['/admin/home']);
      } else {
        this.router.navigate(['/user/home']);
      }
    } else {
      this.router.navigate(['/login']);
    }
  }
}
