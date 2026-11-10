import { BrowserModule } from '@angular/platform-browser';
import { NgModule } from '@angular/core';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AppRoutingModule } from './app-routing.module';
import { AppComponent } from './app.component';

// Interceptor
import { JwtInterceptor } from './interceptors/jwt.interceptor';

// Components
import { LoginComponent } from './components/login/login.component';
import { SignupComponent } from './components/signup/signup.component';
import { HomePageComponent } from './components/home-page/home-page.component';
import { ErrorComponent } from './components/error/error.component';
import { AdminnavComponent } from './components/adminnav/adminnav.component';
import { UsernavComponent } from './components/usernav/usernav.component';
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
import { AdminAddAdminComponent } from './components/admin-add-admin/admin-add-admin.component';
import { OAuthCallbackComponent } from './components/oauth-callback/oauth-callback.component';
import { ForgotPasswordComponent } from './components/forgot-password/forgot-password.component';
import { ResetPasswordComponent } from './components/reset-password/reset-password.component';
import { ExportButtonComponent } from './components/export-button/export-button.component';
import { DateRangeFilterComponent } from './components/date-range-filter/date-range-filter.component';


@NgModule({
  declarations: [
    AppComponent,
    ExportButtonComponent,
    DateRangeFilterComponent,
    LoginComponent,
    SignupComponent,
    HomePageComponent,
    ErrorComponent,
    AdminnavComponent,
    UsernavComponent,
    AdminAddPropertyComponent,
    AdminViewPropertyComponent,
    AdminEditPropertyComponent,
    AdminViewInquiryComponent,
    AdminViewFeedbackComponent,
    AdminControlPanelComponent,
    UserViewPropertiesComponent,
    UserAddInquiryComponent,
    UserViewInquiryComponent,
    UserAddFeedbackComponent,
    UserViewFeedbackComponent,
    AdminAddAdminComponent,
    OAuthCallbackComponent,
    ForgotPasswordComponent,
    ResetPasswordComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    HttpClientModule,
    FormsModule,
    ReactiveFormsModule
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: JwtInterceptor,
      multi: true
    }
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
