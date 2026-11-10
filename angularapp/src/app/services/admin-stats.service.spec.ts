import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { AdminStatsService } from './admin-stats.service';

describe('AdminStatsService', () => {
  let service: AdminStatsService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    service = TestBed.inject(AdminStatsService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('frontend_should_request_admin_stats', () => {
    service.getStats().subscribe(stats => expect(stats.totalInquiries).toBe(3));

    const req = http.expectOne(r => r.url.endsWith('/api/admin/stats'));
    expect(req.request.method).toBe('GET');
    req.flush({ totalProperties: 1, totalInquiries: 3, totalFeedbacks: 2, unresolvedInquiries: 1, highPriorityInquiries: 1 });
  });
});
