import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { of, throwError } from 'rxjs';

import { ExportButtonComponent } from './export-button.component';
import { ExportService } from '../../services/export.service';

describe('ExportButtonComponent', () => {
  let component: ExportButtonComponent;
  let fixture: ComponentFixture<ExportButtonComponent>;
  let exportService: ExportService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      declarations: [ExportButtonComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(ExportButtonComponent);
    component = fixture.componentInstance;
    exportService = TestBed.inject(ExportService);
    fixture.detectChanges();
  });

  it('frontend_should_create_export_button', () => {
    expect(component).toBeTruthy();
  });

  it('frontend_should_request_export_with_filters', () => {
    const spy = spyOn(exportService, 'exportExcel').and.returnValue(of(new Blob(['ID\r\n'])));
    spyOn(URL, 'createObjectURL').and.returnValue('blob:test');
    spyOn(HTMLAnchorElement.prototype, 'click');
    component.entity = 'inquiries';
    component.filters = { status: 'Pending' };

    component.export();

    expect(spy).toHaveBeenCalledWith('inquiries', { status: 'Pending' });
    expect(component.exporting).toBeFalse();
    expect(component.errorMessage).toBe('');
  });

  it('frontend_should_show_error_when_export_fails', () => {
    spyOn(exportService, 'exportExcel').and.returnValue(throwError(() => new Error('403')));

    component.export();

    expect(component.errorMessage).toContain('Export failed');
    expect(component.exporting).toBeFalse();
  });
});
