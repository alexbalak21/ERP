import { Component, inject, signal } from '@angular/core';
import { Router, RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive, FormsModule],
  template: `
    <div class="shell">
      <aside>
        <h2>ERP Platform</h2>
        <div class="searchbox">
          <input placeholder="Search functions…" [(ngModel)]="q" (keyup.enter)="runSearch()" (keyup.escape)="results.set([])" />
          @if (results().length) {
            <div class="results">
              @for (r of results(); track r.code) { <a (click)="go(r.code)">{{ r.label }}</a> }
            </div>
          }
        </div>

        @if (api.favorites().length) {
          <div class="grp">★ Favorites</div>
          @for (i of api.favorites(); track i.code) { <a [routerLink]="['/function', i.code]">{{ i.label }}</a> }
        }
        @if (api.recent().length) {
          <div class="grp">Recent</div>
          @for (i of api.recent(); track i.code) { <a [routerLink]="['/function', i.code]">{{ i.label }}</a> }
        }

        <div class="grp">Development</div>
        <a routerLink="/dictionary" routerLinkActive="active">Dictionary</a>
        <a routerLink="/navigation" routerLinkActive="active">Navigation</a>
        <a routerLink="/scripts" routerLinkActive="active">Scripts</a>

        @for (g of api.menu(); track g.group) {
          <div class="grp">{{ g.group }}</div>
          @for (i of g.items; track i.code) {
            <a [routerLink]="['/function', i.code]">{{ i.label }}</a>
          }
        }
      </aside>
      <main><router-outlet /></main>
    </div>
  `,
})
export class App {
  api = inject(ApiService);
  private router = inject(Router);
  q = '';
  results = signal<any[]>([]);

  constructor() {
    this.api.reloadMenu();
    this.api.loadNavExtras();
  }

  runSearch() {
    if (!this.q.trim()) { this.results.set([]); return; }
    this.api.search(this.q).subscribe(r => this.results.set(r));
  }
  go(code: string) {
    this.results.set([]);
    this.q = '';
    this.router.navigate(['/function', code]);
  }
}
