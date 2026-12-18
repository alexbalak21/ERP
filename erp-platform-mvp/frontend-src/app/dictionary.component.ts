import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

@Component({
  selector: 'app-dictionary',
  imports: [FormsModule],
  template: `
    <h1>Dictionary</h1>
    @if (error()) { <div class="banner err">{{ error() }}</div> }
    @if (info()) { <div class="banner ok">{{ info() }}</div> }

    <div class="cols">
      <section class="card">
        <h3>Tables</h3>
        <table>
          <tr><th>Code</th><th>Label</th><th>Status</th><th></th></tr>
          @for (t of tables(); track t.id) {
            <tr [class.sel]="selected()?.id === t.id" (click)="select(t)">
              <td>{{ t.code }}</td><td>{{ t.label }}</td>
              <td><span class="pill" [class.pub]="t.publicationStatus === 'PUBLISHED'">{{ t.publicationStatus }}</span></td>
              <td><button class="link" (click)="delTable(t); $event.stopPropagation()">delete</button></td>
            </tr>
          }
        </table>
        <div class="row">
          <input placeholder="CODE" [(ngModel)]="newTable.code" />
          <input placeholder="Label" [(ngModel)]="newTable.label" />
          <button (click)="addTable()">Create table</button>
        </div>
      </section>

      <section class="card">
        @if (selected(); as t) {
          <h3>Fields of {{ t.code }}</h3>
          <table>
            <tr><th>Code</th><th>Label</th><th>Type</th><th>Length</th><th>Req.</th><th></th></tr>
            @for (f of fields(); track f.id) {
              <tr>
                <td>{{ f.code }}</td><td>{{ f.label }}</td><td>{{ f.fieldType }}</td>
                <td>{{ f.fieldLength }}</td><td>{{ f.mandatory ? '✓' : '' }}</td>
                <td><button class="link" (click)="delField(f)">delete</button></td>
              </tr>
            }
          </table>
          <div class="row">
            <input placeholder="CODE" [(ngModel)]="newField.code" />
            <input placeholder="Label" [(ngModel)]="newField.label" />
            <select [(ngModel)]="newField.fieldType">
              @for (ty of types; track ty) { <option [value]="ty">{{ ty }}</option> }
            </select>
            <input type="number" placeholder="Length" [(ngModel)]="newField.fieldLength" style="width:80px" />
            <label><input type="checkbox" [(ngModel)]="newField.mandatory" /> required</label>
            <button (click)="addField()">Add field</button>
          </div>
        } @else {
          <p class="muted">Select a table to manage its fields.</p>
        }
      </section>
    </div>

    <section class="card">
      <h3>Objects</h3>
      <table>
        <tr><th>Code</th><th>Label</th><th>Table</th><th>Menu</th><th>Status</th><th></th></tr>
        @for (o of objects(); track o.id) {
          <tr>
            <td>{{ o.code }}</td><td>{{ o.label }}</td><td>{{ o.tableCode }}</td><td>{{ o.menuGroup }}</td>
            <td><span class="pill" [class.pub]="o.publicationStatus === 'PUBLISHED'">{{ o.publicationStatus }}</span></td>
            <td>
              <button (click)="publish(o)">Publish</button>
              <button class="link" (click)="delObject(o)">delete</button>
            </td>
          </tr>
        }
      </table>
      <div class="row">
        <input placeholder="OBJECT CODE" [(ngModel)]="newObject.code" />
        <input placeholder="Label" [(ngModel)]="newObject.label" />
        <select [(ngModel)]="newObject.tableId">
          <option value="">— table —</option>
          @for (t of tables(); track t.id) { <option [value]="t.id">{{ t.code }}</option> }
        </select>
        <input placeholder="Menu group (e.g. Sales)" [(ngModel)]="newObject.menuGroup" />
        <button (click)="addObject()">Create object</button>
      </div>
    </section>
  `,
})
export class DictionaryComponent {
  private api = inject(ApiService);
  types = ['STRING', 'TEXT', 'INTEGER', 'DECIMAL', 'BOOLEAN', 'DATE', 'DATETIME'];

  tables = signal<any[]>([]);
  fields = signal<any[]>([]);
  objects = signal<any[]>([]);
  selected = signal<any | null>(null);
  error = signal('');
  info = signal('');

  newTable: any = { code: '', label: '' };
  newField: any = { code: '', label: '', fieldType: 'STRING', fieldLength: 50, mandatory: false };
  newObject: any = { code: '', label: '', tableId: '', menuGroup: '' };

  constructor() { this.reload(); }

  private fail = (e: any) => { this.info.set(''); this.error.set(this.api.errorText(e)); };
  private ok(msg = '') { this.error.set(''); this.info.set(msg); }

  reload() {
    this.api.tables().subscribe(t => {
      this.tables.set(t);
      const sel = this.selected();
      if (sel) this.selected.set(t.find(x => x.id === sel.id) ?? null);
    });
    this.api.objects().subscribe(o => this.objects.set(o));
    const sel = this.selected();
    if (sel) this.api.fields(sel.id).subscribe(f => this.fields.set(f));
    this.api.reloadMenu();
  }

  select(t: any) {
    this.selected.set(t);
    this.api.fields(t.id).subscribe(f => this.fields.set(f));
  }

  addTable() {
    this.api.createTable(this.newTable).subscribe({
      next: () => { this.newTable = { code: '', label: '' }; this.ok(); this.reload(); },
      error: this.fail,
    });
  }
  delTable(t: any) {
    if (!confirm(`Delete table ${t.code} (metadata only)?`)) return;
    this.api.deleteTable(t.id).subscribe({
      next: () => { if (this.selected()?.id === t.id) { this.selected.set(null); this.fields.set([]); } this.reload(); },
      error: this.fail,
    });
  }
  addField() {
    const t = this.selected();
    if (!t) return;
    this.api.createField({ ...this.newField, tableId: t.id }).subscribe({
      next: () => { this.newField = { code: '', label: '', fieldType: 'STRING', fieldLength: 50, mandatory: false }; this.ok(); this.reload(); },
      error: this.fail,
    });
  }
  delField(f: any) {
    this.api.deleteField(f.id).subscribe({ next: () => this.reload(), error: this.fail });
  }
  addObject() {
    this.api.createObject(this.newObject).subscribe({
      next: () => { this.newObject = { code: '', label: '', tableId: '', menuGroup: '' }; this.ok(); this.reload(); },
      error: this.fail,
    });
  }
  delObject(o: any) {
    this.api.deleteObject(o.id).subscribe({ next: () => this.reload(), error: this.fail });
  }
  publish(o: any) {
    this.api.publishObject(o.id).subscribe({
      next: r => { this.ok(`Published ${r.table}`); this.reload(); },
      error: this.fail,
    });
  }
}
