import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { API_URL } from './config';

export interface SourceStat {
  source: string;
  total: number;
  responses: number;
  responseRate: number;
}

export interface WeekStat {
  weekStart: string;
  count: number;
}

export interface Analytics {
  total: number;
  responses: number;
  responseRate: number;
  interviews: number;
  interviewRate: number;
  byStatus: Record<string, number>;
  bySource: SourceStat[];
  perWeek: WeekStat[];
}

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  private http = inject(HttpClient);

  get() {
    return this.http.get<Analytics>(`${API_URL}/analytics`);
  }
}