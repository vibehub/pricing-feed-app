import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { PricingRecord } from './models';

@Component({
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <div class="card">
      <h2>Search pricing records</h2>

      <div class="row">
        <div>
          <label>Store ID</label><br/>
          <input [(ngModel)]="q.storeId" placeholder="S001"/>
        </div>
        <div>
          <label>SKU</label><br/>
          <input [(ngModel)]="q.sku" placeholder="SKU100"/>
        </div>
        <div>
          <label>Product name contains</label><br/>
          <input [(ngModel)]="q.productName" placeholder="milk"/>
        </div>
        <div>
          <label>Date from</label><br/>
          <input [(ngModel)]="q.dateFrom" type="date"/>
        </div>
        <div>
          <label>Date to</label><br/>
          <input [(ngModel)]="q.dateTo" type="date"/>
        </div>
      </div>

      <div class="row">
        <div>
          <label>Min price</label><br/>
          <input [(ngModel)]="q.minPrice" type="number" step="0.01"/>
        </div>
        <div>
          <label>Max price</label><br/>
          <input [(ngModel)]="q.maxPrice" type="number" step="0.01"/>
        </div>
        <div>
          <label>Page size</label><br/>
          <input [(ngModel)]="q.size" type="number"/>
        </div>
      </div>

      <button (click)="search()" [disabled]="loading">Search</button>
      <span *ngIf="loading">Loading...</span>
      <div *ngIf="error" class="error">{{error}}</div>
    </div>

    <div class="card" *ngIf="rows.length">
      <h3>Results ({{total}})</h3>
      <table>
        <thead>
          <tr>
            <th>Store</th><th>SKU</th><th>Product</th><th>Price</th><th>Date</th><th>Source</th><th>Action</th>
          </tr>
        </thead>
        <tbody>
          <tr *ngFor="let r of rows">
            <td>{{r.storeId}}</td>
            <td>{{r.sku}}</td>
            <td>{{r.productName}}</td>
            <td>{{r.price}}</td>
            <td>{{r.priceDate}}</td>
            <td class="small">{{r.sourceFile || '-'}}</td>
            <td><button (click)="select(r)">Edit</button></td>
          </tr>
        </tbody>
      </table>

      <div style="margin-top:10px;">
        <button (click)="prev()" [disabled]="page<=0">Prev</button>
        <span class="small">Page {{page+1}} / {{totalPages}}</span>
        <button (click)="next()" [disabled]="page+1>=totalPages">Next</button>
      </div>
    </div>

    <div class="card" *ngIf="selected">
      <h3>Edit record</h3>

      <div class="row">
        <div><label>Store ID</label><br/><input [(ngModel)]="selected.storeId"/></div>
        <div><label>SKU</label><br/><input [(ngModel)]="selected.sku"/></div>
        <div><label>Product</label><br/><input [(ngModel)]="selected.productName"/></div>
        <div><label>Price</label><br/><input [(ngModel)]="selected.price" type="number" step="0.01"/></div>
        <div><label>Date</label><br/><input [(ngModel)]="selected.priceDate" type="date"/></div>
      </div>

      <button (click)="save()" [disabled]="saving">Save</button>
      <button (click)="selected=null" [disabled]="saving">Cancel</button>
      <span *ngIf="saving">Saving...</span>
      <div *ngIf="saveMsg" class="success">{{saveMsg}}</div>
      <div *ngIf="saveErr" class="error">{{saveErr}}</div>
    </div>
  `
})
export class SearchComponent {
  q: any = { page: 0, size: 20 };
  rows: PricingRecord[] = [];
  total = 0;
  totalPages = 0;
  page = 0;

  loading = false;
  saving = false;
  error: string | null = null;

  selected: PricingRecord | null = null;
  saveMsg: string | null = null;
  saveErr: string | null = null;

  constructor(private api: ApiService) {}

  search() {
    this.loading = true; this.error = null; this.selected = null;
    const params = { ...this.q, page: this.page, size: this.q.size ?? 20, sort: 'priceDate,desc' };
    this.api.search(params).subscribe({
      next: (p: any) => {
        this.rows = p.content; this.total = p.totalElements;
        this.totalPages = p.totalPages; this.page = p.number;
        this.loading = false;
      },
      error: (e: any) => { this.error = e?.error?.message ?? 'Search failed'; this.loading = false; }
    });
  }

  prev() { this.page = Math.max(0, this.page - 1); this.search(); }
  next() { this.page = Math.min(this.totalPages - 1, this.page + 1); this.search(); }

  select(r: PricingRecord) { this.selected = { ...r }; this.saveMsg = null; this.saveErr = null; }

  save() {
    if (!this.selected) return;
    this.saving = true; this.saveMsg = null; this.saveErr = null;
    this.api.update(this.selected.id, this.selected).subscribe({
      next: () => { this.saveMsg = 'Saved successfully'; this.saving = false; this.search(); this.selected = null; },
      error: (e: any) => { this.saveErr = e?.error?.message ?? 'Save failed'; this.saving = false; }
    });
  }
}
