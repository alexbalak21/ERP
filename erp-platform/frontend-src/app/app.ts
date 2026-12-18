import { Component, inject } from '@angular/core';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { ApiService } from './api.service';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="shell">
      <aside>
        <h2>ERP Platform</h2>
        <div class="grp">Development</div>
        <a routerLink="/dictionary" routerLinkActive="active">Dictionary</a>
        <a routerLink="/scripts" routerLinkActive="active">Scripts</a>
        @for (g of api.menu(); track g.group) {
          <div class="grp">{{ g.group }}</div>
          @for (i of g.items; track i.code) {
            <a [routerLink]="['/object', i.code]" routerLinkActive="active">{{ i.label }}</a>
          }
        }
      </aside>
      <main><router-outlet /></main>
    </div>
  `,
})
export class App {
  api = inject(ApiService);
  constructor() { this.api.reloadMenu(); }
}
