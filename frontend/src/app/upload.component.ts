import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ApiService } from './api.service';

@Component({
  standalone: true,
  imports: [CommonModule],
  template: `
    <div class="card">
      <h2>Upload pricing feed (CSV)</h2>
      <p class="small">Headers: Store ID, SKU, Product Name, Price, Date (YYYY-MM-DD)</p>

      <input type="file" (change)="onFile($event)" accept=".csv" />
      <button (click)="upload()" [disabled]="!file || loading">Upload</button>

      <div *ngIf="loading">Uploading...</div>
      <div *ngIf="result" class="success">
        Inserted: {{result.inserted}}, Updated: {{result.updated}}, Rejected: {{result.rejected}}
      </div>

      <div *ngIf="result?.errors?.length">
        <h3>Errors</h3>
        <ul>
          <li *ngFor="let e of result.errors" class="error">{{e}}</li>
        </ul>
      </div>

      <div *ngIf="error" class="error">{{error}}</div>
    </div>
  `
})
export class UploadComponent {
  file: File | null = null;
  loading = false;
  result: any;
  error: string | null = null;

  constructor(private api: ApiService) {}

  onFile(evt: any) { this.file = evt.target?.files?.[0] ?? null; }

  upload() {
    if (!this.file) return;
    this.loading = true; this.error = null; this.result = null;
    this.api.uploadCsv(this.file).subscribe({
      next: r => { this.result = r; this.loading = false; },
      error: e => { this.error = e?.error?.message ?? 'Upload failed'; this.loading = false; }
    });
  }
}
