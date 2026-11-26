import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterModule } from '@angular/router';
import { FrontQuizService } from '../../../core/services/front-quiz.service';
import { AuthService } from '../../../core/services/auth.service';
import { QuestionResponse, SingleAnswerRequest, SubmitAnswersRequest } from '../../../core/models/quiz.model';

@Component({
  selector: 'app-front-quiz-fill',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule
  ],
  templateUrl: './quiz-fill.component.html',
  styleUrls: ['./quiz-fill.component.scss']
})
export class FrontQuizFillComponent implements OnInit {
  @ViewChild('fillPanel') private fillPanel?: ElementRef<HTMLElement>;

  quizId!: number;
  quizTitle = '';
  quizDescription = '';
  loadError = '';
  loadingQuiz = true;
  canRetry = true;
  questions: QuestionResponse[] = [];

  name = '';
  phone = '';
  email = '';
  age?: number;

  answerMap: { [questionId: number]: SingleAnswerRequest } = {};
  step: 'fill' | 'confirm' | 'submitted' = 'fill';

  errorMessage = '';
  isLoading = false;

  constructor(
    private frontService: FrontQuizService,
    private authService: AuthService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const currentUser = this.authService.getCurrentUser();
    if (currentUser) {
      this.name = currentUser.name || '';
      this.phone = currentUser.phone || '';
      this.email = currentUser.email?.includes('@') ? currentUser.email : '';
      this.age = currentUser.age;
    }

    const id = this.route.snapshot.paramMap.get('id');
    this.quizId = Number(id);
    if (!Number.isSafeInteger(this.quizId) || this.quizId < 1) {
      this.loadingQuiz = false;
      this.canRetry = false;
      this.loadError = '這個問卷網址無效。';
      return;
    }
    this.loadQuiz();
  }

  // 🌟 動態取消邏輯：有登入導回後台清單，沒登入返回前台清單
  onCancel(): void {
    const token = this.authService.getToken();
    if (token) {
      this.router.navigate(['/admin/list']);
    } else {
      this.router.navigate(['/front/list']);
    }
  }

  loadQuiz(): void {
    this.loadingQuiz = true;
    this.canRetry = true;
    this.loadError = '';
    this.frontService.getQuiz(this.quizId).subscribe({
      next: res => {
        this.loadingQuiz = false;
        if (!res.success || !res.data) {
          this.loadError = '找不到這份問卷。';
          return;
        }

        this.quizTitle = res.data.title;
        this.quizDescription = res.data.description;
        if (res.data.status !== 'IN_PROGRESS') {
          this.canRetry = false;
          this.loadError = res.data.status === 'NOT_STARTED'
            ? '這份問卷尚未開放填寫。'
            : res.data.status === 'ENDED' ? '這份問卷已停止收件。' : '這份問卷尚未發布。';
          return;
        }

        this.questions = res.data.questions ?? [];
        if (!this.questions.length) {
          this.canRetry = false;
          this.loadError = '這份問卷目前沒有可填寫的題目。';
          return;
        }
        this.answerMap = {};
        this.questions.forEach(q => this.ensureAnswerMap(q.id));
      },
      error: err => {
        this.loadingQuiz = false;
        this.loadError = err.status === 0 || err.status >= 500
          ? '無法載入問卷，請稍後再試。'
          : '找不到這份問卷，請回公開問卷列表確認。';
        this.canRetry = err.status === 0 || err.status >= 500;
      }
    });
  }

  onSingleSelect(questionId: number, optionId: number): void {
    this.ensureAnswerMap(questionId);
    this.answerMap[questionId].selectedOptions = [optionId];
  }

  onMultiSelect(questionId: number, optionId: number, event: Event): void {
    this.ensureAnswerMap(questionId);
    const checkbox = event.target as HTMLInputElement;
    const selected = this.answerMap[questionId].selectedOptions || [];

    if (checkbox.checked) {
      if (!selected.includes(optionId)) selected.push(optionId);
    } else {
      const index = selected.indexOf(optionId);
      if (index > -1) selected.splice(index, 1);
    }
    this.answerMap[questionId].selectedOptions = selected;
  }

  ensureAnswerMap(qId: number): void {
    if (!this.answerMap[qId]) {
      this.answerMap[qId] = { questionId: qId, selectedOptions: [], answerText: '' };
    }
  }

  getSelectedOptionTexts(q: QuestionResponse): string {
    const selectedIds = this.answerMap[q.id]?.selectedOptions || [];
    if (selectedIds.length === 0) return '未選擇';

    return q.options
      .filter(opt => selectedIds.includes(opt.id))
      .map(opt => `${opt.optionCode}. ${opt.optionText}`)
      .join(', ');
  }

  goToConfirm(): void {
    this.errorMessage = '';

    if (!this.name.trim()) { this.errorMessage = '請輸入姓名'; return; }
    if (!this.phone.trim()) { this.errorMessage = '請輸入手機'; return; }
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
      this.errorMessage = '請輸入有效的電子信箱。';
      return;
    }
    if (this.age != null && (!Number.isInteger(this.age) || this.age < 1 || this.age > 150)) {
      this.errorMessage = '年齡請填寫 1 至 150 之間的整數，或留空。';
      return;
    }

    for (const q of this.questions) {
      if (!q.isRequired) continue;
      const ans = this.answerMap[q.id];

      if (!ans) {
        this.errorMessage = `第 ${q.questionNum} 題尚未回答`;
        return;
      }

      if (q.type === 'TEXT') {
        if (!ans.answerText || !ans.answerText.trim()) {
          this.errorMessage = `第 ${q.questionNum} 題為必填題！`;
          return;
        }
      } else {
        if (!ans.selectedOptions || ans.selectedOptions.length === 0) {
          this.errorMessage = `第 ${q.questionNum} 題請至少選擇一個選項！`;
          return;
        }
      }
    }

    this.setStep('confirm');
  }

  setStep(step: 'fill' | 'confirm' | 'submitted'): void {
    this.step = step;
    this.fillPanel?.nativeElement.scrollTo({ top: 0 });
  }

  submit(): void {
    if (this.isLoading || this.step !== 'confirm') return;
    this.errorMessage = '';

    const payload: SubmitAnswersRequest = {
      quizId: this.quizId,
      user: {
        name: this.name.trim(),
        phone: this.phone.trim(),
        email: this.email.trim(),
        age: this.age
      },
      answers: Object.values(this.answerMap)
    };

    this.isLoading = true;

    this.frontService.submitAnswers(payload).subscribe({
      next: res => {
        this.isLoading = false;
        if (!res.success) {
          this.errorMessage = res.message || '提交失敗';
          return;
        }
        this.setStep('submitted');
      },
      error: err => {
        this.isLoading = false;
        this.errorMessage = err.error?.message || '問卷尚未送出，請再試一次。';
      }
    });
  }
}
