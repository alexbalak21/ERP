import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

const TEMPLATE = `// Available: record, operation, event, object.code, user.username, console.log
if (record.CODE == null || record.CODE === "") {
  throw "Customer code is required";
}`;

@Component({
  selector: 'app-scripts',
  imports: [FormsModule],
  template: `
    <h1>Scripts</h1>
    @if (error()) { <div class="banner err">{{ error() }}</div> }
    @if (info()) { <div class="banner ok">{{ info() }}</div> }

    <div class="cols">
      <section class="card">
        <h3>Scripts</h3>
        <table>
          <tr><th>Code</th><th>Label</th><th>Active</th></tr>
          @for (s of scripts(); track s.id) {
            <tr [class.sel]="cur.id === s.id" (click)="edit(s)">
              <td>{{ s.code }}</td><td>{{ s.label }}</td><td>{{ s.active ? '✓' : '' }}</td>
            </tr>
          }
        </table>
        <button (click)="fresh()">New script</button>
      </section>

      <section class="card">
        <h3>{{ cur.id ? 'Edit ' + cur.code : 'New script' }}</h3>
        <div class="row">
          <input placeholder="CODE" [(ngModel)]="cur.code" [disabled]="!!cur.id" />
          <input placeholder="Label" [(ngModel)]="cur.label" />
          <label><input type="checkbox" [(ngModel)]="cur.active" /> active</label>
        </div>
        <textarea class="code" rows="12" [(ngModel)]="cur.sourceCode"></textarea>
        <div class="row">
          <button (click)="save()">Save</button>
          @if (cur.id) { <button class="danger" (click)="remove()">Delete</button> }
        </div>
      </section>
    </div>

    <section class="card">
      <h3>Bindings (script runs on object event)</h3>
      <table>
        <tr><th>Object</th><th>Event</th><th>Order</th><th>Script</th><th></th></tr>
        @for (b of bindings(); track b.id) {
          <tr><td>{{ b.objectCode }}</td><td>{{ b.event }}</td><td>{{ b.executionOrder }}</td><td>{{ b.scriptCode }}</td>
            <td><button class="link" (click)="unbind(b)">delete</button></td></tr>
        }
      </table>
      <div class="row">
        <select [(ngModel)]="nb.objectId">
          <option value="">— object —</option>
          @for (o of objects(); track o.id) { <option [value]="o.id">{{ o.code }}</option> }
        </select>
        <select [(ngModel)]="nb.event">
          @for (e of events(); track e) { <option [value]="e">{{ e }}</option> }
        </select>
        <select [(ngModel)]="nb.scriptId">
          <option value="">— script —</option>
          @for (s of scripts(); track s.id) { <option [value]="s.id">{{ s.code }}</option> }
        </select>
        <input type="number" placeholder="Order" [(ngModel)]="nb.executionOrder" style="width:80px" />
        <button (click)="bind()">Bind</button>
      </div>
      <p class="muted">BEFORE_* scripts can modify the record or reject the operation by throwing. AFTER_* errors are only logged.</p>
    </section>

    <section class="card">
      <h3>Execution history <button class="link" style="color:#2563eb" (click)="loadHistory()">refresh</button></h3>
      <table>
        <tr><th>Date</th><th>Script</th><th>Object</th><th>Event</th><th>ms</th><th>Status</th><th>Error</th></tr>
        @for (h of history(); track h.id) {
          <tr><td>{{ h.executedAt }}</td><td>{{ h.scriptCode }}</td><td>{{ h.objectCode }}</td><td>{{ h.event }}</td>
            <td>{{ h.durationMs }}</td><td>{{ h.status }}</td><td>{{ h.errorMessage }}</td></tr>
        }
      </table>
    </section>
  `,
})
export class ScriptsComponent {
  private api = inject(ApiService);
  scripts = signal<any[]>([]);
  bindings = signal<any[]>([]);
  objects = signal<any[]>([]);
  events = signal<string[]>([]);
  history = signal<any[]>([]);
  error = signal('');
  info = signal('');
  cur: any = this.blank();
  nb: any = { objectId: '', event: 'BEFORE_CREATE', scriptId: '', executionOrder: 10 };

  constructor() {
    this.api.events().subscribe(e => this.events.set(e));
    this.api.objects().subscribe(o => this.objects.set(o));
    this.reload();
  }

  private blank() { return { id: null, code: '', label: '', sourceCode: TEMPLATE, active: true }; }
  private fail = (e: any) => { this.info.set(''); this.error.set(this.api.errorText(e)); };

  reload() {
    this.api.scripts().subscribe(s => this.scripts.set(s));
    this.api.bindings().subscribe(b => this.bindings.set(b));
    this.loadHistory();
  }
  loadHistory() { this.api.scriptHistory().subscribe(h => this.history.set(h)); }

  fresh() { this.cur = this.blank(); }
  edit(s: any) { this.cur = { ...s }; }

  save() {
    const call = this.cur.id ? this.api.updateScript(this.cur.id, this.cur) : this.api.createScript(this.cur);
    call.subscribe({
      next: s => { this.error.set(''); this.info.set('Saved'); this.cur = { ...s }; this.reload(); },
      error: this.fail,
    });
  }
  remove() {
    if (!confirm('Delete this script?')) return;
    this.api.deleteScript(this.cur.id).subscribe({ next: () => { this.fresh(); this.reload(); }, error: this.fail });
  }
  bind() {
    this.api.bind(this.nb).subscribe({
      next: () => { this.error.set(''); this.reload(); },
      error: this.fail,
    });
  }
  unbind(b: any) { this.api.unbind(b.id).subscribe({ next: () => this.reload(), error: this.fail }); }
}
