import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApiService, API } from './api.service';

describe('ApiService', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('lists records without a search parameter by default', () => {
    api.list('CUSTOMER').subscribe();
    const req = http.expectOne(`${API}/api/data/CUSTOMER`);
    expect(req.request.method).toBe('GET');
    expect(req.request.params.has('search')).toBeFalse();
    req.flush([]);
  });

  it('sends the search term', () => {
    api.list('CUSTOMER', 'opt').subscribe();
    const req = http.expectOne(r => r.url === `${API}/api/data/CUSTOMER`);
    expect(req.request.params.get('search')).toBe('opt');
    req.flush([]);
  });

  it('creates, updates and deletes through the generic data API', () => {
    api.create('CUSTOMER', { CODE: 'C1' }).subscribe();
    const post = http.expectOne(`${API}/api/data/CUSTOMER`);
    expect(post.request.method).toBe('POST');
    expect(post.request.body).toEqual({ CODE: 'C1' });
    post.flush({});

    api.update('CUSTOMER', '1', { NAME: 'x' }).subscribe();
    expect(http.expectOne(`${API}/api/data/CUSTOMER/1`).request.method).toBe('PUT');
    http.match(() => true).forEach(r => r.flush({}));

    api.remove('CUSTOMER', '1').subscribe();
    expect(http.expectOne(`${API}/api/data/CUSTOMER/1`).request.method).toBe('DELETE');
  });

  it('publishes an object', () => {
    api.publishObject('abc').subscribe();
    const req = http.expectOne(`${API}/api/publish/object/abc`);
    expect(req.request.method).toBe('POST');
    req.flush({});
  });

  it('loads the menu into the signal', () => {
    api.reloadMenu();
    http.expectOne(`${API}/api/runtime/menu`).flush([{ group: 'Sales', items: [{ code: 'C', label: 'C', object: 'C' }] }]);
    expect(api.menu().length).toBe(1);
  });

  it('extracts readable error messages', () => {
    expect(api.errorText({ error: { error: 'Field CODE is required' } })).toBe('Field CODE is required');
    expect(api.errorText({ message: 'boom' })).toBe('boom');
    expect(api.errorText({})).toBe('Unexpected error');
  });
});
