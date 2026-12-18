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

          <h3 style="margin-top:20px">Indexes</h3>
          <table>
            <tr><th>Name</th><th>Fields</th><th>Unique</th><th></th></tr>
            @for (i of indexes(); track i.id) {
              <tr><td>{{ i.name }}</td><td>{{ i.fields.join(', ') }}</td><td>{{ i.uniqueFlag ? '✓' : '' }}</td>
                <td><button class="link" (click)="delIndex(i)">delete</button></td></tr>
            }
          </table>
          <div class="row">
            <input placeholder="INDEX_NAME" [(ngModel)]="newIndex.name" />
            <select multiple [(ngModel)]="newIndex.fieldIds" style="min-width:140px">
              @for (f of fields(); track f.id) { <option [value]="f.id">{{ f.code }}</option> }
            </select>
            <label><input type="checkbox" [(ngModel)]="newIndex.uniqueFlag" /> unique</label>
            <button (click)="addIndex()">Add index</button>
          </div>

          <h3 style="margin-top:20px">Relations (many-to-one)</h3>
          <table>
            <tr><th>Source field</th><th>Target</th><th></th></tr>
            @for (r of relations(); track r.id) {
              <tr><td>{{ r.sourceField }}</td><td>{{ r.targetTable }}.{{ r.targetField }}</td>
                <td><button class="link" (click)="delRelation(r)">delete</button></td></tr>
            }
          </table>
          <div class="row">
            <select [(ngModel)]="newRel.sourceFieldId">
              <option value="">— source field —</option>
              @for (f of fields(); track f.id) { <option [value]="f.id">{{ f.code }}</option> }
            </select>
            <select [(ngModel)]="newRel.targetFieldId">
              <option value="">— target field —</option>
              @for (f of allFields(); track f.id) { <option [value]="f.id">{{ tableCode(f.tableId) }}.{{ f.code }}</option> }
            </select>
            <button (click)="addRelation()">Add relation</button>
          </div>
          <p class="muted">A foreign key is created at publish time when the target table is published and its target field has a unique index.</p>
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
  relations = signal<any[]>([]);
  indexes = signal<any[]>([]);
  allFields = signal<any[]>([]);
  newIndex: any = { name: '', fieldIds: [], uniqueFlag: false };
  newRel: any = { sourceFieldId: '', targetFieldId: '' };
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
    if (sel) this.loadExtras(sel.id);
    this.api.reloadMenu();
  }

  select(t: any) {
    this.selected.set(t);
    this.loadExtras(t.id);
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
  loadExtras(tableId: string) {
    this.api.fields(tableId).subscribe(f => this.fields.set(f));
    this.api.relations(tableId).subscribe(r => this.relations.set(r));
    this.api.indexes(tableId).subscribe(i => this.indexes.set(i));
    this.api.allFields().subscribe(f => this.allFields.set(f));
  }
  tableCode(id: string) { return this.tables().find(t => t.id === id)?.code ?? ''; }

  addIndex() {
    const t = this.selected();
    if (!t) return;
    this.api.createIndex({ ...this.newIndex, tableId: t.id }).subscribe({
      next: () => { this.newIndex = { name: '', fieldIds: [], uniqueFlag: false }; this.ok(); this.reload(); },
      error: this.fail,
    });
  }
  delIndex(i: any) { this.api.deleteIndex(i.id).subscribe({ next: () => this.reload(), error: this.fail }); }
  addRelation() {
    this.api.createRelation(this.newRel).subscribe({
      next: () => { this.newRel = { sourceFieldId: '', targetFieldId: '' }; this.ok(); this.reload(); },
      error: this.fail,
    });
  }
  delRelation(r: any) { this.api.deleteRelation(r.id).subscribe({ next: () => this.reload(), error: this.fail }); }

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
