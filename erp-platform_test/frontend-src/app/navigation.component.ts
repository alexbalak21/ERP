import { Component, inject, signal } from '@angular/core';
import { Router, ActivatedRoute } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

/** /function/:code — resolves a function to its object, records the access, then opens it. */
@Component({ selector: 'app-function', template: `<p class="muted">Opening…</p>` })
export class FunctionComponent {
  constructor() {
    const api = inject(ApiService), router = inject(Router);
    inject(ActivatedRoute).paramMap.subscribe(p => {
      const code = p.get('code')!;
      api.openFunction(code).subscribe({
        next: r => {
          api.loadNavExtras();
          router.navigate(['/object', r.object], { queryParams: { f: r.code }, replaceUrl: true });
        },
        error: () => router.navigate(['/dictionary'], { replaceUrl: true }),
      });
    });
  }
}

@Component({
  selector: 'app-navigation',
  imports: [FormsModule],
  template: `
    <h1>Navigation</h1>
    @if (error()) { <div class="banner err">{{ error() }}</div> }
    <div class="cols">
      <section class="card">
        <h3>Modules</h3>
        <table>
          <tr><th>Code</th><th>Label</th><th>Order</th><th></th></tr>
          @for (m of modules(); track m.id) {
            <tr><td>{{ m.code }}</td><td>{{ m.label }}</td><td>{{ m.displayOrder }}</td>
              <td><button class="link" (click)="delModule(m)">delete</button></td></tr>
          }
        </table>
        <div class="row">
          <input placeholder="CODE" [(ngModel)]="nm.code" style="width:110px" />
          <input placeholder="Label" [(ngModel)]="nm.label" />
          <input type="number" placeholder="Order" [(ngModel)]="nm.displayOrder" style="width:80px" />
          <button (click)="addModule()">Add module</button>
        </div>
      </section>

      <section class="card">
        <h3>Functions</h3>
        <table>
          <tr><th>Code</th><th>Label</th><th>Object</th><th>Module</th><th></th></tr>
          @for (f of functions(); track f.id) {
            <tr><td>{{ f.code }}</td><td>{{ f.label }}</td><td>{{ f.objectCode }}</td><td>{{ f.moduleCode }}</td>
              <td><button class="link" (click)="delFunction(f)">delete</button></td></tr>
          }
        </table>
        <div class="row">
          <input placeholder="CODE" [(ngModel)]="nf.code" style="width:130px" />
          <input placeholder="Label" [(ngModel)]="nf.label" />
          <select [(ngModel)]="nf.objectId">
            <option value="">— object —</option>
            @for (o of objects(); track o.id) { <option [value]="o.id">{{ o.code }}</option> }
          </select>
          <select [(ngModel)]="nf.moduleId">
            <option value="">— module —</option>
            @for (m of modules(); track m.id) { <option [value]="m.id">{{ m.code }}</option> }
          </select>
          <button (click)="addFunction()">Add function</button>
        </div>
        <p class="muted">Publishing an object creates its function and module automatically. A function appears in the menu once its object is published.</p>
      </section>
    </div>
  `,
})
export class NavigationComponent {
  private api = inject(ApiService);
  modules = signal<any[]>([]);
  functions = signal<any[]>([]);
  objects = signal<any[]>([]);
  error = signal('');
  nm: any = { code: '', label: '', displayOrder: 100 };
  nf: any = { code: '', label: '', objectId: '', moduleId: '' };

  constructor() { this.reload(); }

  private fail = (e: any) => this.error.set(this.api.errorText(e));

  reload() {
    this.api.modules().subscribe(m => this.modules.set(m));
    this.api.functions().subscribe(f => this.functions.set(f));
    this.api.objects().subscribe(o => this.objects.set(o));
    this.api.reloadMenu();
  }
  addModule() {
    this.api.createModule(this.nm).subscribe({
      next: () => { this.nm = { code: '', label: '', displayOrder: 100 }; this.error.set(''); this.reload(); },
      error: this.fail,
    });
  }
  delModule(m: any) { this.api.deleteModule(m.id).subscribe({ next: () => this.reload(), error: this.fail }); }
  addFunction() {
    this.api.createFunction(this.nf).subscribe({
      next: () => { this.nf = { code: '', label: '', objectId: '', moduleId: '' }; this.error.set(''); this.reload(); },
      error: this.fail,
    });
  }
  delFunction(f: any) { this.api.deleteFunction(f.id).subscribe({ next: () => this.reload(), error: this.fail }); }
}
