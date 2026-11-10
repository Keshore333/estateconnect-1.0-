import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ExportService } from './export.service';

describe('ExportService', () => {
  let service: ExportService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    service = TestBed.inject(ExportService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('frontend_should_create_export_service', () => {
    expect(service).toBeTruthy();
  });

  it('frontend_should_send_only_real_filters', () => {
    service.exportExcel('properties', { keyword: ' villa ', type: 'All Types', status: '' }).subscribe();

    const req = http.expectOne(r => r.url.endsWith('/api/export/properties'));
    expect(req.request.method).toBe('GET');
    expect(req.request.params.get('keyword')).toBe('villa');
    expect(req.request.params.has('type')).toBeFalse();
    expect(req.request.params.has('status')).toBeFalse();
    req.flush(new Blob(['ID\r\n']));
  });
});
