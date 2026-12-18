import { Routes } from '@angular/router';
import { DictionaryComponent } from './dictionary.component';
import { ScriptsComponent } from './scripts.component';
import { NavigationComponent, FunctionComponent } from './navigation.component';
import { ObjectComponent } from './object.component';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'dictionary' },
  { path: 'dictionary', component: DictionaryComponent },
  { path: 'scripts', component: ScriptsComponent },
  { path: 'navigation', component: NavigationComponent },
  { path: 'function/:code', component: FunctionComponent },
  { path: 'object/:code', component: ObjectComponent },
];
