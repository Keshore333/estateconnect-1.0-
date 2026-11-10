import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { HomePageComponent } from './components/home-page/home-page.component';
import { ErrorComponent } from './components/error/error.component';
import { AdminAddPropertyComponent } from './components/admin-add-property/admin-add-property.component';
import { AdminViewPropertyComponent } from './components/admin-view-property/admin-view-property.component';
import { AdminEditPropertyComponent } from './components/admin-edit-property/admin-edit-property.component';
import { AdminViewInquiryComponent } from './components/admin-view-inquiry/admin-view-inquiry.component';
import { AdminViewFeedbackComponent } from './components/admin-view-feedback/admin-view-feedback.component';
import { AdminControlPanelComponent } from './components/admin-control-panel/admin-control-panel.component';
import { UserViewPropertiesComponent } from './components/user-view-properties/user-view-properties.component';
import { UserAddInquiryComponent } from './components/user-add-inquiry/user-add-inquiry.component';
import { UserViewInquiryComponent } from './components/user-view-inquiry/user-view-inquiry.component';
import { UserAddFeedbackComponent } from './components/user-add-feedback/user-add-feedback.component';
import { UserViewFeedbackComponent } from './components/user-view-feedback/user-view-feedback.component';
import { AuthGuard } from './guards/auth.guard';
import { AdminAddAdminComponent } from './components/admin-add-admin/admin-add-admin.component';
import {
  OAuthCallbackComponent
} from './components/oauth-callback/oauth-callback.component';
import { ForgotPasswordComponent } from './components/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './components/reset-password/reset-password.component';
const routes: Routes = [
  { path: '', redirectTo: 'login', pathMatch: 'full' },
  { path: 'login', component: LoginComponent },
  { path: 'signup', component: SignupComponent },
  { path: 'forgot-password', component: ForgotPasswordComponent },
  { path: 'reset-password', component: ResetPasswordComponent },
  { path: 'error', component: ErrorComponent },

  // Admin Protected Routes
  { path: 'admin', redirectTo: 'admin/home', pathMatch: 'full' },
  { path: 'admin/home', component: HomePageComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/add-property', component: AdminAddPropertyComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/view-property', component: AdminViewPropertyComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/view-properties', component: AdminViewPropertyComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/properties', component: AdminViewPropertyComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/edit-property/:id', component: AdminEditPropertyComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/view-inquiry', component: AdminViewInquiryComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/view-inquiries', component: AdminViewInquiryComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/inquiries', component: AdminViewInquiryComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/view-feedback', component: AdminViewFeedbackComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/view-feedbacks', component: AdminViewFeedbackComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/feedbacks', component: AdminViewFeedbackComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/add-admin', component: AdminAddAdminComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },
  { path: 'admin/control-panel', component: AdminControlPanelComponent, canActivate: [AuthGuard], data: { role: 'Admin' } },

  // User Protected Routes
  { path: 'user', redirectTo: 'user/home', pathMatch: 'full' },
  { path: 'user/home', component: HomePageComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/view-property', component: UserViewPropertiesComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/view-properties', component: UserViewPropertiesComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/properties', component: UserViewPropertiesComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/add-inquiry/:propertyId', component: UserAddInquiryComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/add-inquiry', component: UserAddInquiryComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/view-inquiry', component: UserViewInquiryComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/view-inquiries', component: UserViewInquiryComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/my-inquiries', component: UserViewInquiryComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/add-feedback', component: UserAddFeedbackComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/feedback', component: UserAddFeedbackComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/view-feedback', component: UserViewFeedbackComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/view-feedbacks', component: UserViewFeedbackComponent, canActivate: [AuthGuard], data: { role: 'User' } },
  { path: 'user/my-feedback', component: UserViewFeedbackComponent, canActivate: [AuthGuard], data: { role: 'User' } },

  // Protected Generic / Shortcut Aliases specified in requirements
  { path: 'home', component: HomePageComponent, canActivate: [AuthGuard] },
  { path: 'dashboard', component: AdminControlPanelComponent, canActivate: [AuthGuard] },
  { path: 'properties', component: UserViewPropertiesComponent, canActivate: [AuthGuard] },
  { path: 'inquiries', component: AdminViewInquiryComponent, canActivate: [AuthGuard] },
  { path: 'feedback', component: AdminViewFeedbackComponent, canActivate: [AuthGuard] },

  {
    path: 'oauth-callback',
    component: OAuthCallbackComponent
  },
  // Wildcard
  { path: '**', redirectTo: 'login' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
