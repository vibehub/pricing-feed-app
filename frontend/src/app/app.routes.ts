import { Routes } from '@angular/router';
import { UploadComponent } from './upload.component';
import { SearchComponent } from './search.component';

export const routes: Routes = [
  { path: '', redirectTo: 'upload', pathMatch: 'full' },
  { path: 'upload', component: UploadComponent },
  { path: 'search', component: SearchComponent },
  { path: '**', redirectTo: 'upload' }
];
