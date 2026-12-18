import { TestBed, ComponentFixture } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ActivatedRoute, convertToParamMap } from '@angular/router';
import { of } from 'rxjs';
import { ObjectComponent } from './object.component';
import { API } from './api.service';

const DEF = {
  object: 'DEMO',
  label: 'Demo',
  fields: [
    { code: 'NAME', label: 'Name', type: 'STRING', length: 10, mandatory: true },
    { code: 'NOTE', label: 'Note', type: 'TEXT', mandatory: false },
    { code: 'QTY', label: 'Qty', type: 'INTEGER', mandatory: false },
    { code: 'PRICE', label: 'Price', type: 'DECIMAL', mandatory: false },
    { code: 'ACTIVE', label: 'Active', type: 'BOOLEAN', mandatory: false },
    { code: 'DAY', label: 'Day', type: 'DATE', mandatory: false },
    { code: 'AT', label: 'At', type: 'DATETIME', mandatory: false },
  ],
};

describe('ObjectComponent (dynamic grid and form)', () => {
  let fixture: ComponentFixture<ObjectComponent>;
  let http: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ObjectComponent],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            paramMap: of(convertToParamMap({ code: 'DEMO' })),
            snapshot: { queryParamMap: convertToParamMap({}) },
          },
        },
      ],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
    fixture = TestBed.createComponent(ObjectComponent);
    fixture.detectChanges();
    http.expectOne(`${API}/api/runtime/object/DEMO`).flush(DEF);
    http.expectOne(r => r.url === `${API}/api/data/DEMO`).flush([
      { id: '1', NAME: 'Alpha', ACTIVE: true, QTY: 2 },
    ]);
    fixture.detectChanges();
  });

  afterEach(() => http.verify());

  const el = () => fixture.nativeElement as HTMLElement;

  it('renders one grid column per field', () => {
    const headers = Array.from(el().querySelectorAll('th')).map(h => h.textContent!.trim());
    expect(headers).toEqual(['Name', 'Note', 'Qty', 'Price', 'Active', 'Day', 'At']);
  });

  it('renders the right input for each field type', () => {
    expect(el().querySelectorAll('input[type=text]').length).toBe(1);
    expect(el().querySelectorAll('textarea').length).toBe(1);
    expect(el().querySelectorAll('input[type=number]').length).toBe(2);
    expect(el().querySelectorAll('input[type=checkbox]').length).toBe(1);
    expect(el().querySelectorAll('input[type=date]').length).toBe(1);
    expect(el().querySelectorAll('input[type=datetime-local]').length).toBe(1);
  });

  it('applies the STRING length to the text input', () => {
    const input = el().querySelector('input[type=text]') as HTMLInputElement;
    expect(input.maxLength).toBe(10);
  });

  it('shows loaded rows and marks booleans', () => {
    const cells = Array.from(el().querySelectorAll('tbody tr, table tr')).map(r => r.textContent);
    expect(cells.some(c => c!.includes('Alpha') && c!.includes('✓'))).toBeTrue();
  });

  it('creates a new record with POST', () => {
    const cmp = fixture.componentInstance;
    cmp.rec = { NAME: 'Beta' };
    cmp.save();
    const req = http.expectOne(`${API}/api/data/DEMO`);
    expect(req.request.method).toBe('POST');
    expect(req.request.body).toEqual({ NAME: 'Beta' });
    req.flush({});
    http.expectOne(r => r.url === `${API}/api/data/DEMO`).flush([]);
  });

  it('updates the selected record with PUT', () => {
    const cmp = fixture.componentInstance;
    cmp.edit({ id: '1', NAME: 'Alpha' });
    cmp.rec.NAME = 'Alpha2';
    cmp.save();
    const req = http.expectOne(`${API}/api/data/DEMO/1`);
    expect(req.request.method).toBe('PUT');
    req.flush({});
    http.expectOne(r => r.url === `${API}/api/data/DEMO`).flush([]);
  });

  it('shows the server error message', () => {
    const cmp = fixture.componentInstance;
    cmp.save();
    http.expectOne(`${API}/api/data/DEMO`).flush({ error: 'Field NAME is required' }, { status: 400, statusText: 'Bad Request' });
    fixture.detectChanges();
    expect(el().querySelector('.banner.err')?.textContent).toContain('Field NAME is required');
  });
});
