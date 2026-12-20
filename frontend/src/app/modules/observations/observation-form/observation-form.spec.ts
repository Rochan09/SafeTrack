import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ObservationFormComponent } from './observation-form.component';

describe('ObservationForm', () => {
  let component: ObservationFormComponent;
  let fixture: ComponentFixture<ObservationFormComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ObservationFormComponent],
    }).compileComponents();

    fixture = TestBed.createComponent(ObservationFormComponent);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});



