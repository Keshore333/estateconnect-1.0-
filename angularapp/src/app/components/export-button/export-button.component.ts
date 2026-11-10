import { Component, Input } from '@angular/core';
import { ExportEntity, ExportFilters, ExportService } from '../../services/export.service';
import { todayIso } from '../../shared/validation-rules';

/**
 * "Export Excel" button for the admin list pages.
 *
 * Usage: <app-export-button entity="properties" [filters]="{ keyword: searchTerm, type: selectedType }">
 *
 * Exports every row that matches the page's current filters (not only the
 * page on screen) and saves it as e.g. properties-2026-10-10.xlsx.
 */
@Component({
  selector: 'app-export-button',
  templateUrl: './export-button.component.html',
  styleUrls: ['./export-button.component.css']
})
export class ExportButtonComponent {
  /** Which list to export. */
  @Input() entity: ExportEntity = 'properties';
  /** The page's current filter values; "All …" values are ignored. */
  @Input() filters: ExportFilters = {};

  exporting = false;
  errorMessage = '';

  constructor(private exportService: ExportService) {}

  /** Downloads the Excel file and saves it through a temporary link. */
  export(): void {
    this.exporting = true;
    this.errorMessage = '';

    this.exportService.exportExcel(this.entity, this.filters).subscribe({
      next: (file) => {
        this.save(file, `${this.entity}-${todayIso()}.xlsx`);
        this.exporting = false;
      },
      error: () => {
        this.errorMessage = 'Export failed. Please try again.';
        this.exporting = false;
      }
    });
  }

  /** Lets the browser save a downloaded file under the given name. */
  private save(file: Blob, fileName: string): void {
    const url = URL.createObjectURL(file);
    const link = document.createElement('a');
    link.href = url;
    link.download = fileName;
    link.click();
    // Free the memory once the browser has started the download.
    setTimeout(() => URL.revokeObjectURL(url));
  }
}
