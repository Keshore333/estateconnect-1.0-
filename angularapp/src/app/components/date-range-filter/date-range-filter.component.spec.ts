import { ComponentFixture, TestBed } from '@angular/core/testing';
import { FormsModule } from '@angular/forms';

import { DateRangeFilterComponent } from './date-range-filter.component';
import { DateRange } from '../../shared/date-range';
import { todayIso } from '../../shared/validation-rules';

describe('DateRangeFilterComponent', () => {
  let component: DateRangeFilterComponent;
  let fixture: ComponentFixture<DateRangeFilterComponent>;
  let emitted: DateRange[];

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [DateRangeFilterComponent]
    }).compileComponents();

    fixture = TestBed.createComponent(DateRangeFilterComponent);
    component = fixture.componentInstance;
    emitted = [];
    component.rangeChange.subscribe((range: DateRange) => emitted.push(range));
    fixture.detectChanges();
  });

  it('frontend_should_create_date_range_filter', () => {
    expect(component).toBeTruthy();
  });

  it('frontend_should_emit_today_for_today_preset', () => {
    component.preset = 'today';
    component.onPresetChange();
    expect(emitted).toEqual([{ fromDate: todayIso(), toDate: todayIso() }]);
  });

  it('frontend_should_cover_seven_days_for_last7', () => {
    component.preset = 'last7';
    component.onPresetChange();
    const range = emitted[0];
    const days = (Date.parse(range.toDate) - Date.parse(range.fromDate)) / 86400000;
    expect(days).toBe(6);
    expect(range.toDate).toBe(todayIso());
  });

  it('frontend_should_emit_no_range_for_all_time', () => {
    component.preset = 'all';
    component.onPresetChange();
    expect(emitted).toEqual([{ fromDate: '', toDate: '' }]);
  });

  it('frontend_should_reject_custom_range_backwards', () => {
    component.preset = 'custom';
    component.customFrom = '2026-10-10';
    component.customTo = '2026-10-01';
    component.onCustomChange();
    expect(emitted.length).toBe(0);
    expect(component.errorMessage).toContain('From date');
  });

  it('frontend_should_emit_custom_range', () => {
    component.preset = 'custom';
    component.customFrom = '2026-09-01';
    component.customTo = '2026-09-30';
    component.onCustomChange();
    expect(emitted).toEqual([{ fromDate: '2026-09-01', toDate: '2026-09-30' }]);
  });
});
