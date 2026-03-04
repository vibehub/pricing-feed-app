import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Page, PricingRecord } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private baseUrl = 'http://localhost:8080/api/prices';
  constructor(private http: HttpClient) {}

  uploadCsv(file: File): Observable<any> {
    const form = new FormData();
    form.append('file', file);
    return this.http.post(`${this.baseUrl}/upload`, form);
  }

  search(params: any): Observable<Page<PricingRecord>> {
    let p = new HttpParams();
    Object.entries(params).forEach(([k, v]) => {
      if (v !== undefined && v !== null && String(v).trim() !== '') p = p.set(k, String(v));
    });
    return this.http.get<Page<PricingRecord>>(this.baseUrl, { params: p });
  }

  update(id: string, record: PricingRecord): Observable<PricingRecord> {
    return this.http.put<PricingRecord>(`${this.baseUrl}/${id}`, record);
  }
}
