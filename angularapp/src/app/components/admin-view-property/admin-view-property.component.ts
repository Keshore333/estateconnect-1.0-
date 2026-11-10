import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { Property } from '../../models/property.model';
import { PropertyService } from '../../services/property.service';
import {
  ADMIN_EDIT_PROPERTY_ROUTE,
  ALL_TYPES,
  PROPERTY_PAGE_SIZE,
  PROPERTY_TYPES,
  PropertyStatus
} from '../../shared/property.constants';

/**
 * Admin page listing every property ("Manage Properties").
 *
 * Supports keyword search, a type filter and server-side pagination. From
 * each row the admin can open the edit form or delete the property after a
 * confirmation pop-up.
 */
@Component({
  selector: 'app-admin-view-property',
  templateUrl: './admin-view-property.component.html',
  styleUrls: ['./admin-view-property.component.css']
})
export class AdminViewPropertyComponent implements OnInit {

  /** Rows shown in the table (the current page). */
  filteredProperties: Property[] = [];
  searchTerm = '';
  selectedType: string = ALL_TYPES;
  loading = false;

  // Values used by the template.
  readonly allTypes = ALL_TYPES;
  readonly types = PROPERTY_TYPES;
  readonly statusAvailable = PropertyStatus.Available;
  readonly statusSold = PropertyStatus.Sold;

  // Pagination
  page = 0;
  size = PROPERTY_PAGE_SIZE;
  totalPages = 0;
  totalElements = 0;

  // Delete pop-up
  showDeleteModal = false;
  propertyToDeleteId: number | null = null;

  constructor(
    private readonly propertyService: PropertyService,
    private readonly router: Router
  ) {}

  /** Loads the first page when the page opens. */
  ngOnInit(): void {
    this.loadProperties();
  }

  /** Loads the current page using the search text and the type filter. */
  loadProperties(): void {
    this.loading = true;

    const keyword = this.searchTerm.trim();
    const type = this.selectedType === ALL_TYPES ? '' : this.selectedType;

    this.propertyService.searchProperties(keyword, type, '', this.page, this.size).subscribe({
      next: (data) => {
        if (data && data.content) {
          this.filteredProperties = data.content;
          this.totalPages = data.totalPages;
          this.totalElements = data.totalElements;
        } else {
          // The backend returned a plain list: show it as one page.
          this.filteredProperties = data || [];
          this.totalPages = 1;
        }
        this.loading = false;
      },
      error: (error) => {
        console.error('Error loading properties', error);
        this.loading = false;
      }
    });
  }

  /** The search text changed: go back to the first page and reload. */
  onSearchChange(): void {
    this.page = 0;
    this.loadProperties();
  }

  /** The type filter changed: go back to the first page and reload. */
  onTypeChange(): void {
    this.page = 0;
    this.loadProperties();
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
   * Opens the edit form for one property.
   * @param propertyId id of the property to edit
   */
  editProperty(propertyId?: number): void {
    if (propertyId !== undefined && propertyId !== null) {
      this.router.navigate([ADMIN_EDIT_PROPERTY_ROUTE, propertyId]);
    }
  }

  /**
   * Opens the delete confirmation pop-up.
   * @param propertyId id of the property to delete
   */
  openDeleteModal(propertyId?: number): void {
    if (propertyId !== undefined && propertyId !== null) {
      this.propertyToDeleteId = propertyId;
      this.showDeleteModal = true;
    }
  }

  /** Closes the delete pop-up without deleting. */
  cancelDelete(): void {
    this.resetDeleteModal();
  }

  /** Deletes the selected property, closes the pop-up and reloads the list. */
  confirmDelete(): void {
    if (this.propertyToDeleteId !== null) {
      this.propertyService.deleteProperty(this.propertyToDeleteId).subscribe({
        next: () => this.afterDelete(),
        error: (error) => {
          console.error('Error deleting property', error);
          this.afterDelete();
        }
      });
    }
  }

  /** Closes the delete pop-up and reloads the current page. */
  private afterDelete(): void {
    this.resetDeleteModal();
    this.loadProperties();
  }

  /** Clears the delete pop-up state. */
  private resetDeleteModal(): void {
    this.showDeleteModal = false;
    this.propertyToDeleteId = null;
  }
}
