import { Component, OnInit, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { extractError } from './api-error';
import { Analytics, AnalyticsService } from './analytics.service';
import { STATUSES } from './application.service';

@Component({
  selector: 'app-analytics',
  template: `
    <div class="page">
      <div class="topbar">
        <h2>Analytics</h2>
        <button class="secondary" (click)="back()">← Back to board</button>
      </div>

      @if (error()) { <p class="error">{{ error() }}</p> }

      @if (data(); as d) {
        @if (d.total === 0) {
          <p>No data yet. Add some applications first.</p>
        } @else {
          <div class="stats">
            <div class="stat"><span class="num">{{ d.total }}</span><span>Applications</span></div>
            <div class="stat"><span class="num">{{ d.responseRate }}%</span><span>Response rate</span></div>
            <div class="stat"><span class="num">{{ d.interviewRate }}%</span><span>Reached interview</span></div>
            <div class="stat"><span class="num">{{ d.interviews }}</span><span>Interviews / offers</span></div>
          </div>

          <div class="panel">
            <h3>Applications per week (last 8 weeks)</h3>
            @for (w of d.perWeek; track w.weekStart) {
              <div class="bar-row">
                <span class="bar-label">{{ w.weekStart }}</span>
                <div class="bar-track">
                  <div class="bar" [style.width.%]="(w.count / maxWeek(d)) * 100"></div>
                </div>
                <span class="bar-value">{{ w.count }}</span>
              </div>
            }
            <small>Only applications with an applied date are counted here.</small>
          </div>

          <div class="panel">
            <h3>Pipeline</h3>
            @for (s of statuses; track s.value) {
              <div class="bar-row">
                <span class="bar-label">{{ s.label }}</span>
                <div class="bar-track">
                  <div class="bar alt" [style.width.%]="((d.byStatus[s.value] ?? 0) / d.total) * 100"></div>
                </div>
                <span class="bar-value">{{ d.byStatus[s.value] ?? 0 }}</span>
              </div>
            }
          </div>

          <div class="panel">
            <h3>Which source works best?</h3>
            <table>
              <thead>
                <tr><th>Source</th><th>Applied</th><th>Responses</th><th>Response rate</th></tr>
              </thead>
              <tbody>
                @for (s of d.bySource; track s.source) {
                  <tr>
                    <td>{{ s.source }}</td>
                    <td>{{ s.total }}</td>
                    <td>{{ s.responses }}</td>
                    <td>{{ s.responseRate }}%</td>
                  </tr>
                }
              </tbody>
            </table>
            <small>With only a few applications per source, treat these rates as rough hints.</small>
          </div>
        }
      }
    </div>
  `,
})
export class AnalyticsComponent implements OnInit {
  private api = inject(AnalyticsService);
  private router = inject(Router);

  statuses = STATUSES;
  data = signal<Analytics | null>(null);
  error = signal('');

  ngOnInit() {
    this.api.get().subscribe({
      next: (d) => this.data.set(d),
      error: (err) => this.error.set(extractError(err)),
    });
  }

  maxWeek(d: Analytics) {
    return Math.max(1, ...d.perWeek.map((w) => w.count));
  }

  back() {
    this.router.navigate(['/applications']);
  }
}