import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { FrontQuizService } from '../../../core/services/front-quiz.service';
import { AuthService } from '../../../core/services/auth.service';
import { QuizResponseDto } from '../../../core/models/quiz.model';
import { QuizDateFilterComponent, parseQuizDateRange } from '../../../shared/quiz-date-filter/quiz-date-filter.component';

@Component({
  selector: 'app-front-quiz-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, QuizDateFilterComponent],
  templateUrl: './quiz-list.component.html',
  styleUrls: ['./quiz-list.component.scss'] // 這裡幫您補上了 styleUrls，確保樣式檔有被載入
})
export class FrontQuizListComponent implements OnInit {
  quizzes: QuizResponseDto[] = [];
  searchTitle = '';
  startDate = '';
  endDate = '';

  currentPage = 0;
  pageSize = 10;
  totalPages = 0;
  totalElements = 0;

  isLoading = false;
  errorMessage = '';
  filterError = '';
  hasAppliedFilters = false;

  constructor(
    private frontService: FrontQuizService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadQuizzes();
  }

  get hasFilters(): boolean {
    return Boolean(this.searchTitle.trim() || this.startDate || this.endDate);
  }

  clearFilters(): void {
    this.searchTitle = '';
    this.startDate = '';
    this.endDate = '';
    this.loadQuizzes(0);
  }

  loadQuizzes(page = 0): void {
    if (page < 0 || this.isLoading) return;
    this.filterError = '';
    const dates = parseQuizDateRange(this.startDate, this.endDate);
    if ('error' in dates) {
      this.filterError = dates.error;
      return;
    }
    this.errorMessage = '';
    this.hasAppliedFilters = this.hasFilters;
    this.currentPage = page;
    this.isLoading = true;

    this.frontService.getFrontQuizzes(
      this.searchTitle.trim(),
      dates.startDate,
      dates.endDate,
      this.currentPage,
      this.pageSize
    ).subscribe({
      next: res => {
        this.isLoading = false;
        if (!res.success) {
          this.errorMessage = res.message || '取得問卷列表失敗';
          return;
        }
        this.quizzes = res.data.content;
        this.totalPages = res.data.totalPages;
        this.totalElements = res.data.totalElements;
      },
      error: err => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || '取得問卷列表失敗';
      }
    });
  }

  fillQuiz(id: number): void {
    this.router.navigate(['/front/quiz', id]);
  }

  // 新增管理員登入方法
  goToLogin(): void {
    this.router.navigate([this.authService.isLoggedIn() ? '/admin/list' : '/login']);
  }

  // 將英文狀態轉換為中文
  getStatusText(status: string): string {
    switch (status) {
      case 'DRAFT': return '草稿';
      case 'NOT_STARTED': return '尚未開始';
      case 'IN_PROGRESS': return '進行中';
      case 'ENDED': return '已結束';
      default: return '狀態未確認';
    }
  }
}
