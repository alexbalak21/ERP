import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export const API = 'http://localhost:8080';

export interface MenuGroup { group: string; items: { code: string; label: string }[]; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  menu = signal<MenuGroup[]>([]);

  reloadMenu() {
    this.http.get<MenuGroup[]>(`${API}/api/runtime/menu`).subscribe({
      next: m => this.menu.set(m),
      error: () => this.menu.set([]),
    });
  }

  // dictionary
  tables() { return this.http.get<any[]>(`${API}/api/meta/tables`); }
  createTable(b: any) { return this.http.post<any>(`${API}/api/meta/tables`, b); }
  deleteTable(id: string) { return this.http.delete(`${API}/api/meta/tables/${id}`); }
  fields(tableId: string) { return this.http.get<any[]>(`${API}/api/meta/fields`, { params: { tableId } }); }
  createField(b: any) { return this.http.post<any>(`${API}/api/meta/fields`, b); }
  deleteField(id: string) { return this.http.delete(`${API}/api/meta/fields/${id}`); }
  objects() { return this.http.get<any[]>(`${API}/api/meta/objects`); }
  createObject(b: any) { return this.http.post<any>(`${API}/api/meta/objects`, b); }
  deleteObject(id: string) { return this.http.delete(`${API}/api/meta/objects/${id}`); }
  publishObject(id: string) { return this.http.post<any>(`${API}/api/publish/object/${id}`, {}); }

  // runtime
  describe(code: string) { return this.http.get<any>(`${API}/api/runtime/object/${code}`); }
  list(code: string, search = '') {
    return this.http.get<any[]>(`${API}/api/data/${code}`, { params: search ? { search } : {} });
  }
  create(code: string, rec: any) { return this.http.post<any>(`${API}/api/data/${code}`, rec); }
  update(code: string, id: string, rec: any) { return this.http.put<any>(`${API}/api/data/${code}/${id}`, rec); }
  remove(code: string, id: string) { return this.http.delete(`${API}/api/data/${code}/${id}`); }

  errorText(e: any): string {
    return e?.error?.error ?? e?.error?.message ?? e?.message ?? 'Unexpected error';
  }
}
