import { Component, OnDestroy, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { AdminQuizService } from '../../../core/services/admin-quiz.service';
import { QuestionStatDto, QuizResponse, QuizStatisticsResponse } from '../../../core/models/quiz.model';
import { forkJoin } from 'rxjs';
import { Chart, registerables } from 'chart.js';

Chart.register(...registerables);

@Component({
  selector: 'app-admin-quiz-stat',
  standalone: true,
  imports: [CommonModule, RouterModule],
  templateUrl: './quiz-stat.component.html',
  styleUrls: ['./quiz-stat.component.scss']
})
export class AdminQuizStatComponent implements OnInit, OnDestroy {
  activeTab: 'responses' | 'statistics' = 'statistics';
  quizId!: number;

  responses: QuizResponse[] = [];
  statData?: QuizStatisticsResponse;
  textAnswersOpenMap: { [questionId: number]: boolean } = {};

  errorMessage = '';
  isLoading = false;
  private chartFrame?: number;
  private readonly charts = new Map<number, Chart>();

  constructor(
    private adminService: AdminQuizService,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    this.quizId = Number(this.route.snapshot.paramMap.get('id'));
    if (!Number.isSafeInteger(this.quizId) || this.quizId < 1) {
      this.quizId = 0;
      this.errorMessage = '這個問卷網址無效。';
      return;
    }
    this.loadData();
  }

  ngOnDestroy(): void {
    if (this.chartFrame !== undefined) cancelAnimationFrame(this.chartFrame);
    this.charts.forEach(chart => chart.destroy());
  }

  switchTab(tab: 'responses' | 'statistics'): void {
    this.activeTab = tab;
    if (tab === 'statistics') this.scheduleCharts();
  }

  loadData(): void {
    this.isLoading = true;
    this.errorMessage = '';
    this.charts.forEach(chart => chart.destroy());
    this.charts.clear();
    forkJoin({
      responses: this.adminService.getQuizResponses(this.quizId),
      stats: this.adminService.getQuizStatistics(this.quizId)
    }).subscribe({
      next: ({ responses, stats }) => {
        this.isLoading = false;
        if (!responses.success || !stats.success || !stats.data) {
          this.errorMessage = '無法讀取統計與填答紀錄。';
          return;
        }
        this.responses = responses.data ?? [];
        this.statData = stats.data;
        this.scheduleCharts();
      },
      error: err => {
        this.isLoading = false;
        this.errorMessage = err.status === 0 || err.status >= 500
          ? '無法連線取得統計，請稍後再試。'
          : '無法查看這份問卷的統計，請確認問卷是否存在或是否有權限。';
      }
    });
  }

  hasVotes(question: QuestionStatDto): boolean {
    return question.optionStats?.some(option => option.count > 0) ?? false;
  }

  private scheduleCharts(): void {
    if (this.chartFrame !== undefined) cancelAnimationFrame(this.chartFrame);
    this.chartFrame = requestAnimationFrame(() => {
      this.chartFrame = undefined;
      if (this.activeTab === 'statistics') this.renderCharts();
    });
  }

  private renderCharts(): void {
    if (!this.statData?.questionStats) return;

    this.statData.questionStats.forEach(q => {
      if (q.type !== 'TEXT' && q.optionStats && this.hasVotes(q)) {
        const canvasId = 'pie-chart-' + q.questionId;
        const canvas = document.getElementById(canvasId) as HTMLCanvasElement;

        if (canvas) {
          const existingChart = this.charts.get(q.questionId);
          if (existingChart) {
            existingChart.resize();
            return;
          }

          const labels = q.optionStats.map(option => option.optionText);
          const counts = q.optionStats.map(option => option.count);

          const chart = new Chart(canvas, {
            type: 'pie',
            data: {
              labels: labels,
              datasets: [{
                data: counts,
                // 🌟 改為與羊皮紙和佈告欄相近的古典大地色系
                backgroundColor: [
                  '#8c5830', '#556b2f', '#bc8f8f', '#b8860b', '#cd853f', '#a0522d', '#6b4423'
                ],
                borderColor: '#f5eedc',
                borderWidth: 1.5
              }]
            },
            options: {
              responsive: true,
              animation: false,
              maintainAspectRatio: false,
              plugins: {
                legend: {
                  position: 'bottom',
                  labels: {
                    color: '#1a0f07',
                    font: {
                      weight: 'bold',
                      size: 11
                    }
                  }
                }
              }
            }
          });
          this.charts.set(q.questionId, chart);
        }
      }
    });
  }

  toggleTextAnswers(questionId: number): void {
    this.textAnswersOpenMap[questionId] = !this.textAnswersOpenMap[questionId];
  }
}
