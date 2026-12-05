import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AdminQuizService } from '../../../core/services/admin-quiz.service';
import { AuthService } from '../../../core/services/auth.service';
import { QuizResponseDto } from '../../../core/models/quiz.model';
import { QuizDateFilterComponent, parseQuizDateRange } from '../../../shared/quiz-date-filter/quiz-date-filter.component';

@Component({
  selector: 'app-admin-quiz-list',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterModule, QuizDateFilterComponent],
  templateUrl: './quiz-list.component.html',
  styleUrls: ['./quiz-list.component.scss']   // 🌟 加這行，樣式才會套用
})
export class AdminQuizListComponent implements OnInit {
  quizzes: QuizResponseDto[] = [];
  searchTitle = '';
  startDate = '';
  endDate = '';

  currentPage = 0;
  pageSize = 10;
  totalPages = 0;

  isLoading = false;
  errorMessage = '';
  filterError = '';
  hasAppliedFilters = false;

  currentUserId: number | null = null;
  selectedQuizIds: number[] = [];
  isDeleting = false;
  actionMessage = '';
  actionError = '';

  constructor(
    private adminService: AdminQuizService,
    private authService: AuthService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.currentUserId = this.authService.getCurrentUserId();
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
    if (page < 0 || this.isLoading || this.isDeleting) return;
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
    this.selectedQuizIds = [];

    this.adminService.getAdminQuizzes(
      this.searchTitle.trim() || undefined,
      dates.startDate,
      dates.endDate,
      this.currentPage,
      this.pageSize
    ).subscribe({
      next: res => {
        this.isLoading = false;
        if (res.success) {
          this.quizzes = res.data.content;
          this.totalPages = res.data.totalPages;
        } else {
          this.errorMessage = res.message || '載入問卷失敗';
        }
      },
      error: err => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || '載入問卷失敗';
      }
    });
  }

  isMyQuiz(quiz: QuizResponseDto): boolean {
    const ownerId = quiz.userId ?? quiz.creatorId;
    return !!this.currentUserId && ownerId === this.currentUserId;
  }

  canEdit(quiz: QuizResponseDto): boolean {
    return this.isMyQuiz(quiz) && (quiz.status === 'DRAFT' || quiz.status === 'NOT_STARTED');
  }

  canDelete(quiz: QuizResponseDto): boolean {
    return this.isMyQuiz(quiz) && (quiz.status === 'DRAFT' || quiz.status === 'ENDED');
  }

  getDeleteRestriction(quiz: QuizResponseDto): string {
    if (quiz.status === 'IN_PROGRESS') return '問卷正在收件，結束後才能勾選或刪除。';
    if (quiz.status === 'NOT_STARTED') return '問卷已發布，結束後才能勾選或刪除。';
    return '只能刪除自己建立的草稿或已結束的問卷。';
  }

  toggleSelect(id: number, event: Event): void {
    const checked = (event.target as HTMLInputElement).checked;
    if (checked) {
      if (!this.selectedQuizIds.includes(id)) {
        this.selectedQuizIds.push(id);
      }
    } else {
      this.selectedQuizIds = this.selectedQuizIds.filter(itemId => itemId !== id);
    }
  }

  getStatusText(status: string): string {
    switch (status) {
      case 'DRAFT': return '草稿';
      case 'NOT_STARTED': return '尚未開始';
      case 'IN_PROGRESS': return '進行中';
      case 'ENDED': return '已結束';
      default: return '狀態未確認';
    }
  }

  createQuiz(): void {
    this.router.navigate(['/admin/quiz/create']);
  }

  editQuiz(id: number): void {
    this.router.navigate(['/admin/quiz/edit', id]);
  }

  viewStats(id: number): void {
    this.router.navigate(['/admin/quiz/stat', id]);
  }

  fillQuiz(id: number): void {
    this.router.navigate(['/front/quiz', id]);
  }

  deleteQuiz(quiz: QuizResponseDto): void {
    if (!this.canDelete(quiz)) {
      this.actionMessage = '';
      this.actionError = this.getDeleteRestriction(quiz);
      return;
    }
    this.removeQuizzes([quiz.id], '確定要刪除「' + quiz.title + '」嗎？');
  }

  deleteBatch(): void {
    this.removeQuizzes([...this.selectedQuizIds], '確定要刪除所選的 ' + this.selectedQuizIds.length + ' 份問卷嗎？');
  }

  private removeQuizzes(ids: number[], prompt: string): void {
    if (this.isDeleting || !ids.length || !confirm(prompt)) return;
    this.isDeleting = true;
    this.actionMessage = '';
    this.actionError = '';

    const request = ids.length === 1
      ? this.adminService.deleteQuiz(ids[0])
      : this.adminService.deleteQuizzesBatch(ids);

    request.subscribe({
      next: res => {
        this.isDeleting = false;
        if (!res.success) {
          this.actionError = res.message || '刪除失敗，請再試一次。';
          return;
        }
        this.actionMessage = '已刪除 ' + ids.length + ' 份問卷。';
        const page = ids.length === this.quizzes.length ? Math.max(0, this.currentPage - 1) : this.currentPage;
        this.loadQuizzes(page);
      },
      error: err => {
        this.isDeleting = false;
        this.actionError = err.error?.message || '刪除失敗，請再試一次。';
      }
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }
}
