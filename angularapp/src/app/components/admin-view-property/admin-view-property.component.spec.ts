import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AdminViewPropertyComponent } from './admin-view-property.component';
      
describe('AdminViewPropertyComponent', () => {
  let component: AdminViewPropertyComponent;
  let fixture: ComponentFixture<AdminViewPropertyComponent>;

  beforeEach(() => {
    TestBed.configureTestingModule({
      declarations: [AdminViewPropertyComponent]
    });
    fixture = TestBed.createComponent(AdminViewPropertyComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
