import { Component, OnInit } from '@angular/core';
import { forkJoin } from 'rxjs';
import { PropertyService } from '../../services/property.service';
import { AdminStatsService } from '../../services/admin-stats.service';
import { Property } from '../../models/property.model';

/** How many of the newest properties the "Detailed Information" table shows. */
const RECENT_PROPERTY_COUNT = 10;

/**
 * Admin Control Panel: five number cards and the newest properties.
 *
 * The counts come from GET /api/admin/stats (counted in the database) and the
 * table from the property search (newest first, one small page), so the page
 * stays fast with thousands of rows.
 */
@Component({
  selector: 'app-admin-control-panel',
  templateUrl: './admin-control-panel.component.html',
  styleUrls: ['./admin-control-panel.component.css']
})
export class AdminControlPanelComponent implements OnInit {
  totalFeedbacks = 0;
  totalInquiries = 0;
  totalProperties = 0;
  unresolvedInquiries = 0;
  highPriorityInquiries = 0;

  /** The newest properties, at most RECENT_PROPERTY_COUNT. */
  properties: Property[] = [];
  readonly recentCount = RECENT_PROPERTY_COUNT;
  loading = false;
  hasData = false;
  errorMessage = '';

  constructor(
    private propertyService: PropertyService,
    private statsService: AdminStatsService
  ) {}

  ngOnInit(): void {
    this.loadMetrics();
  }

  /** Loads the counts and the newest properties together. */
  loadMetrics(): void {
    this.loading = true;
    this.errorMessage = '';
    forkJoin({
      stats: this.statsService.getStats(),
      recent: this.propertyService.searchProperties('', '', '', 0, RECENT_PROPERTY_COUNT, 'propertyId', 'desc')
    }).subscribe({
      next: ({ stats, recent }) => {
        this.totalProperties = stats.totalProperties;
        this.totalInquiries = stats.totalInquiries;
        this.totalFeedbacks = stats.totalFeedbacks;
        this.unresolvedInquiries = stats.unresolvedInquiries;
        this.highPriorityInquiries = stats.highPriorityInquiries;
        this.properties = recent?.content || [];

        this.hasData = (this.totalProperties + this.totalInquiries + this.totalFeedbacks) > 0;
        this.loading = false;
      },
      error: () => {
        this.errorMessage = 'Could not load the dashboard. Please refresh the page.';
        this.loading = false;
      }
    });
  }
}
