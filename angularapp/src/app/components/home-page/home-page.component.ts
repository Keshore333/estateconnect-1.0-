import { Component, OnInit } from '@angular/core';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-home-page',
  templateUrl: './home-page.component.html',
  styleUrls: ['./home-page.component.css']
})
export class HomePageComponent implements OnInit {
  isAdmin = false;

  constructor(private authService: AuthService) {}

  ngOnInit(): void {
    const role = this.authService.getUserRole();
    this.isAdmin = role ? role.toLowerCase() === 'admin' : false;

    this.authService.userRole$.subscribe((r) => {
      this.isAdmin = r ? r.toLowerCase() === 'admin' : false;
    });
  }
}
