import { ComponentFixture, TestBed } from '@angular/core/testing';

import { UserViewPropertiesComponent } from './user-view-properties.component';

describe('UserViewPropertiesComponent', () => {
  let component: UserViewPropertiesComponent;
  let fixture: ComponentFixture<UserViewPropertiesComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [UserViewPropertiesComponent]
    });
    fixture = TestBed.createComponent(UserViewPropertiesComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
