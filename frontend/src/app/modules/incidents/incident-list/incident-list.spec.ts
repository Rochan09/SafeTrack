import { ComponentFixture, TestBed } from '@angular/core/testing';

import { IncidentListComponent } from './incident-list.component';

describe('IncidentList', () => {
  let component: IncidentListComponent;
  let fixture: ComponentFixture<IncidentListComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [IncidentListComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(IncidentListComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});



