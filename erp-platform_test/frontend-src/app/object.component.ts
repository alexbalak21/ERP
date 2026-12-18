import { Component, inject, signal } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

@Component({
  selector: 'app-object',
  imports: [FormsModule],
  template: `
    @if (def(); as d) {
      <h1>{{ d.label }}
        @if (fn) { <button class="link star" (click)="toggleFav()">{{ isFav() ? '★' : '☆' }}</button> }
      </h1>
      @if (error()) { <div class="banner err">{{ error() }}</div> }

      <div class="cols">
        <section class="card">
          <div class="row">
            <input placeholder="Search…" [(ngModel)]="search" (keyup.enter)="load()" />
            <button (click)="load()">Search</button>
            <button (click)="newRecord()">New</button>
          </div>
          <table>
            <tr>@for (f of d.fields; track f.code) { <th>{{ f.label }}</th> }</tr>
            @for (r of rows(); track r.id) {
              <tr [class.sel]="selectedId() === r.id" (click)="edit(r)">
                @for (f of d.fields; track f.code) {
                  <td>{{ f.type === 'BOOLEAN' ? (r[f.code] ? '✓' : '') : r[f.code] }}</td>
                }
              </tr>
            }
          </table>
          @if (rows().length === 0) { <p class="muted">No records.</p> }
        </section>

        <section class="card">
          <h3>{{ selectedId() ? 'Edit record' : 'New record' }}</h3>
          @for (f of d.fields; track f.code) {
            <label class="field">
              <span>{{ f.label }}@if (f.mandatory) {<b> *</b>}</span>
              @switch (f.type) {
                @case ('BOOLEAN') { <input type="checkbox" [(ngModel)]="rec[f.code]" /> }
                @case ('TEXT') { <textarea rows="3" [(ngModel)]="rec[f.code]"></textarea> }
                @case ('INTEGER') { <input type="number" step="1" [(ngModel)]="rec[f.code]" /> }
                @case ('DECIMAL') { <input type="number" step="any" [(ngModel)]="rec[f.code]" /> }
                @case ('DATE') { <input type="date" [(ngModel)]="rec[f.code]" /> }
                @case ('DATETIME') { <input type="datetime-local" [(ngModel)]="rec[f.code]" /> }
                @default { <input type="text" [maxLength]="f.length ?? 524288" [(ngModel)]="rec[f.code]" /> }
              }
            </label>
          }
          <div class="row">
            <button (click)="save()">Save</button>
            @if (selectedId()) { <button class="danger" (click)="remove()">Delete</button> }
          </div>
        </section>
      </div>
    } @else if (error()) {
      <div class="banner err">{{ error() }}</div>
    }
  `,
})
export class ObjectComponent {
  private api = inject(ApiService);
  private route = inject(ActivatedRoute);

  code = '';
  fn: string | null = null;
  def = signal<any | null>(null);
  rows = signal<any[]>([]);
  selectedId = signal<string | null>(null);
  error = signal('');
  search = '';
  rec: any = {};

  constructor() {
    this.route.paramMap.subscribe(p => {
      this.code = p.get('code')!;
      this.fn = this.route.snapshot.queryParamMap.get('f');
      this.def.set(null);
      this.error.set('');
      this.newRecord();
      this.api.describe(this.code).subscribe({
        next: d => { this.def.set(d); this.load(); },
        error: e => this.error.set(this.api.errorText(e)),
      });
    });
  }

  load() {
    this.api.list(this.code, this.search).subscribe({
      next: r => this.rows.set(r),
      error: e => this.error.set(this.api.errorText(e)),
    });
  }

  isFav() { return this.api.favorites().some(f => f.code === this.fn); }
  toggleFav() {
    if (!this.fn) return;
    const call = this.isFav() ? this.api.removeFavorite(this.fn) : this.api.addFavorite(this.fn);
    call.subscribe(() => this.api.loadNavExtras());
  }

  newRecord() { this.selectedId.set(null); this.rec = {}; }

  edit(r: any) {
    this.selectedId.set(r.id);
    this.rec = { ...r };
    for (const f of this.def()?.fields ?? []) {
      if (f.type === 'DATETIME' && typeof this.rec[f.code] === 'string') this.rec[f.code] = this.rec[f.code].substring(0, 16);
    }
  }

  save() {
    const id = this.selectedId();
    const call = id ? this.api.update(this.code, id, this.rec) : this.api.create(this.code, this.rec);
    call.subscribe({
      next: () => { this.error.set(''); this.newRecord(); this.load(); },
      error: e => this.error.set(this.api.errorText(e)),
    });
  }

  remove() {
    const id = this.selectedId();
    if (!id || !confirm('Delete this record?')) return;
    this.api.remove(this.code, id).subscribe({
      next: () => { this.newRecord(); this.load(); },
      error: e => this.error.set(this.api.errorText(e)),
    });
  }
}
