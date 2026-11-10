import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { PropertyService } from '../../services/property.service';
import { Property } from '../../models/property.model';
import { PROPERTY_PAGE_SIZE, USER_ADD_INQUIRY_ROUTE } from '../../shared/property.constants';

/**
 * User page listing the properties available to browse, one page at a time,
 * with an "Inquire" action on each row.
 */
@Component({
  selector: 'app-user-view-properties',
  templateUrl: './user-view-properties.component.html',
  styleUrls: ['./user-view-properties.component.css']
})
export class UserViewPropertiesComponent implements OnInit {
  properties: Property[] = [];
  loading = false;

  // Pagination state
  page = 0;
  size = PROPERTY_PAGE_SIZE;
  totalPages = 0;
  totalElements = 0;

  constructor(private propertyService: PropertyService, private router: Router) {}

  /** Loads the first page when the page opens. */
  ngOnInit(): void {
    this.loadProperties();
  }

  /** Loads the current page of properties (no filters). */
  loadProperties(): void {
    this.loading = true;
    this.propertyService.searchProperties('', '', '', this.page, this.size).subscribe({
      next: (data) => {
        if (data && data.content) {
          this.properties = data.content;
          this.totalPages = data.totalPages;
          this.totalElements = data.totalElements;
        } else {
          this.properties = data || [];
          this.totalPages = 1;
        }
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  /** Loads the next page, if there is one. */
  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadProperties();
    }
  }

  /** Loads the previous page, if there is one. */
  previousPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadProperties();
    }
  }

  /**
   * Opens the inquiry form with this property pre-selected.
   * @param prop the property the user wants to ask about
   */
  inquireProperty(prop: Property): void {
    this.router.navigate([USER_ADD_INQUIRY_ROUTE], {
      queryParams: {
        propertyId: prop.propertyId,
        title: prop.title
      }
    });
  }
}
