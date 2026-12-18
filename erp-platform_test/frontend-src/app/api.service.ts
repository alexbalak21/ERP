import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';

export const API = 'http://localhost:8080';

export interface NavItem { code: string; label: string; object: string; }
export interface MenuGroup { group: string; items: NavItem[]; }

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);
  menu = signal<MenuGroup[]>([]);
  favorites = signal<NavItem[]>([]);
  recent = signal<NavItem[]>([]);

  reloadMenu() {
    this.http.get<MenuGroup[]>(`${API}/api/runtime/menu`).subscribe({
      next: m => this.menu.set(m),
      error: () => this.menu.set([]),
    });
  }

  loadNavExtras() {
    this.http.get<NavItem[]>(`${API}/api/runtime/favorites`).subscribe(f => this.favorites.set(f));
    this.http.get<NavItem[]>(`${API}/api/runtime/recent`).subscribe(r => this.recent.set(r));
  }
  openFunction(code: string) { return this.http.get<any>(`${API}/api/runtime/function/${code}`); }
  addFavorite(code: string) { return this.http.post(`${API}/api/runtime/favorites/${code}`, {}); }
  removeFavorite(code: string) { return this.http.delete(`${API}/api/runtime/favorites/${code}`); }
  search(query: string) { return this.http.get<any[]>(`${API}/api/search`, { params: { query } }); }

  // navigation admin
  modules() { return this.http.get<any[]>(`${API}/api/meta/modules`); }
  createModule(b: any) { return this.http.post<any>(`${API}/api/meta/modules`, b); }
  deleteModule(id: string) { return this.http.delete(`${API}/api/meta/modules/${id}`); }
  functions() { return this.http.get<any[]>(`${API}/api/meta/functions`); }
  createFunction(b: any) { return this.http.post<any>(`${API}/api/meta/functions`, b); }
  deleteFunction(id: string) { return this.http.delete(`${API}/api/meta/functions/${id}`); }

  // dictionary
  tables() { return this.http.get<any[]>(`${API}/api/meta/tables`); }
  createTable(b: any) { return this.http.post<any>(`${API}/api/meta/tables`, b); }
  deleteTable(id: string) { return this.http.delete(`${API}/api/meta/tables/${id}`); }
  fields(tableId: string) { return this.http.get<any[]>(`${API}/api/meta/fields`, { params: { tableId } }); }
  createField(b: any) { return this.http.post<any>(`${API}/api/meta/fields`, b); }
  deleteField(id: string) { return this.http.delete(`${API}/api/meta/fields/${id}`); }
  relations(tableId: string) { return this.http.get<any[]>(`${API}/api/meta/relations`, { params: { tableId } }); }
  createRelation(b: any) { return this.http.post<any>(`${API}/api/meta/relations`, b); }
  deleteRelation(id: string) { return this.http.delete(`${API}/api/meta/relations/${id}`); }
  allFields() { return this.http.get<any[]>(`${API}/api/meta/fields`); }
  indexes(tableId: string) { return this.http.get<any[]>(`${API}/api/meta/indexes`, { params: { tableId } }); }
  createIndex(b: any) { return this.http.post<any>(`${API}/api/meta/indexes`, b); }
  deleteIndex(id: string) { return this.http.delete(`${API}/api/meta/indexes/${id}`); }
  objects() { return this.http.get<any[]>(`${API}/api/meta/objects`); }
  createObject(b: any) { return this.http.post<any>(`${API}/api/meta/objects`, b); }
  deleteObject(id: string) { return this.http.delete(`${API}/api/meta/objects/${id}`); }
  publishObject(id: string) { return this.http.post<any>(`${API}/api/publish/object/${id}`, {}); }

  // scripts
  scripts() { return this.http.get<any[]>(`${API}/api/meta/scripts`); }
  createScript(b: any) { return this.http.post<any>(`${API}/api/meta/scripts`, b); }
  updateScript(id: string, b: any) { return this.http.put<any>(`${API}/api/meta/scripts/${id}`, b); }
  deleteScript(id: string) { return this.http.delete(`${API}/api/meta/scripts/${id}`); }
  events() { return this.http.get<string[]>(`${API}/api/meta/script-events`); }
  bindings() { return this.http.get<any[]>(`${API}/api/meta/script-bindings`); }
  bind(b: any) { return this.http.post<any>(`${API}/api/meta/script-bindings`, b); }
  unbind(id: string) { return this.http.delete(`${API}/api/meta/script-bindings/${id}`); }
  scriptHistory() { return this.http.get<any[]>(`${API}/api/runtime/script-history`); }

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
