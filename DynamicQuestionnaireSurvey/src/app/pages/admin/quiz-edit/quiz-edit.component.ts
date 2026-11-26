import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { CommonModule } from '@angular/common'; // 👈 供 *ngIf, *ngFor 使用
import { FormsModule } from '@angular/forms'; // 👈 供 [(ngModel)] 使用
import { ActivatedRoute, Router, RouterModule } from '@angular/router'; // 👈 供 routerLink 使用
import { AdminQuizService } from '../../../core/services/admin-quiz.service';
import { QuestionRequest, QuestionType, QuizRequest, OptionRequest } from '../../../core/models/quiz.model';

@Component({
  selector: 'app-admin-quiz-edit',
  standalone: true, // 👈 1. 補上這行
  imports: [
    CommonModule,  // 👈 2. 匯入 CommonModule
    FormsModule,   // 👈 3. 匯入 FormsModule (解決 ngModel 錯誤的關鍵！)
    RouterModule   // 👈 4. 匯入 RouterModule (解決 routerLink 錯誤)
  ],
  templateUrl: './quiz-edit.component.html',
   styleUrls: ['./quiz-edit.component.scss']
})
export class AdminQuizEditComponent implements OnInit {

  @ViewChild('editPanel') private editPanel?: ElementRef<HTMLElement>;

  currentTab: 'basic' | 'questions' | 'preview' = 'basic';
  quizId?: number;

  // Basic
  title = '';
  description = '';
  startDate = '';
  endDate = '';
  isPublished = false;

  // Questions
  questions: QuestionRequest[] = [];

  // Question Form
  qTitle = '';
  qIsRequired = true;
  qType: QuestionType = 'SINGLE';
  options: OptionRequest[] = [{ optionCode: 'A', optionText: '' }];
  editingQuestionIndex: number | null = null;

  validationError = '';
  isLoading = false;
  loadingQuiz = false;
  loadError = '';

  constructor(
    private adminService: AdminQuizService,
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit(): void {
    const idParam = this.route.snapshot.paramMap.get('id');
    if (idParam) {
      this.quizId = Number(idParam);
      this.loadQuizDetail(this.quizId);
    }
  }

  // ==========================================
  // 取消按鈕邏輯：返回後台管理清單
  // ==========================================
  onCancel(): void {
    this.router.navigate(['/admin/list']);
  }

  // ==========================================
  // Load Existing Quiz
  // ==========================================
  loadQuizDetail(id: number): void {
    this.loadError = '';
    this.loadingQuiz = true;

    this.adminService.getAdminQuizById(id).subscribe({
      next: res => {
        this.loadingQuiz = false;

        if (!res.success || !res.data) {
          this.loadError = '找不到這份問卷。';
          return;
        }

        const target = res.data;
        this.title = target.title;
        this.description = target.description;
        this.startDate = target.startDate;
        this.endDate = target.endDate;
        this.isPublished = target.isPublished;

        if (target.questions) {
          this.questions = target.questions.map(q => ({
            questionNum: q.questionNum,
            title: q.title,
            type: q.type,
            isRequired: q.isRequired,
            options: q.options?.map(opt => ({
              optionCode: opt.optionCode,
              optionText: opt.optionText
            }))
          }));
        }
      },
      error: err => {
        this.loadingQuiz = false;
        this.loadError = err.status === 0 || err.status >= 500 ? '無法載入問卷，請稍後重試。' : '無法開啟這份問卷。';
      }
    });
  }

  showTab(tab: 'basic' | 'questions' | 'preview'): void {
    if (this.isLoading) return;
    this.currentTab = tab;
    this.editPanel?.nativeElement.scrollTo({ top: 0 });
  }

  goToQuestionsStep(): void {
    if (this.isLoading) return;
    if (this.validateBasicDetails()) this.showTab('questions');
  }

  private validateBasicDetails(): boolean {
    this.validationError = '';
    if (!this.title.trim()) { this.validationError = '問卷名稱尚未填寫'; return false; }
    if (this.title.length > 50) { this.validationError = '問卷名稱不可超過50字'; return false; }
    if (!this.description.trim()) { this.validationError = '問卷說明尚未填寫'; return false; }
    if (this.description.length > 300) { this.validationError = '問卷說明不可超過300字'; return false; }
    if (!this.startDate || !this.endDate) { this.validationError = '請選擇開始與結束日期'; return false; }
    if (this.endDate < this.startDate) {
      this.validationError = '結束日期不可早於開始日期';
      return false;
    }
    return true;
  }

  addOption(): void {
    if (this.options.length >= 26) {
      this.validationError = '最多只能建立26個選項';
      return;
    }
    const code = String.fromCharCode(65 + this.options.length);
    this.options.push({ optionCode: code, optionText: '' });
  }

  removeOption(index: number): void {
    if (this.options.length <= 1) {
      this.validationError = '至少保留一個選項';
      return;
    }
    this.options.splice(index, 1);
    this.rebuildOptionCodes();
  }

  rebuildOptionCodes(): void {
    this.options.forEach((option, index) => {
      option.optionCode = String.fromCharCode(65 + index);
    });
  }

  changeQuestionType(): void {
    if (this.qType === 'TEXT') {
      this.options = [];
      return;
    }
    if (this.options.length === 0) {
      this.options = [{ optionCode: 'A', optionText: '' }];
    }
  }

  saveQuestion(): void {
    this.validationError = '';
    if (!this.qTitle.trim()) { this.validationError = '題目尚未填寫'; return; }
    if (this.qTitle.length > 200) { this.validationError = '題目不可超過200字'; return; }

    if (this.qType !== 'TEXT') {
      if (this.options.length === 0) { this.validationError = '選擇題至少需要一個選項'; return; }
      if (this.options.some(option => !option.optionText.trim())) {
        this.validationError = '選擇題請填寫完整選項';
        return;
      }
    }

    const questionDto: QuestionRequest = {
      questionNum: this.editingQuestionIndex !== null ? this.editingQuestionIndex + 1 : this.questions.length + 1,
      title: this.qTitle.trim(),
      type: this.qType,
      isRequired: this.qIsRequired,
      options: this.qType !== 'TEXT'
        ? this.options.map(o => ({ optionCode: o.optionCode, optionText: o.optionText.trim() }))
        : []
    };

    if (this.editingQuestionIndex !== null) {
      this.questions[this.editingQuestionIndex] = questionDto;
      this.editingQuestionIndex = null;
    } else {
      this.questions.push(questionDto);
    }
    this.resetQuestionForm();
  }

  resetQuestionForm(): void {
    this.qTitle = '';
    this.qIsRequired = true;
    this.qType = 'SINGLE';
    this.options = [{ optionCode: 'A', optionText: '' }];
    this.editingQuestionIndex = null;
  }

  editQuestion(index: number): void {
    const q = this.questions[index];
    this.editingQuestionIndex = index;
    this.qTitle = q.title;
    this.qIsRequired = q.isRequired;
    this.qType = q.type;
    this.options = q.options ? q.options.map(o => ({ optionCode: o.optionCode, optionText: o.optionText })) : [];
  }

  deleteQuestion(index: number): void {
    this.questions.splice(index, 1);
    this.questions.forEach((q, i) => q.questionNum = i + 1);
    this.resetQuestionForm();
  }

  goToPreview(): void {
    if (this.isLoading) return;
    if (!this.validateBasicDetails()) {
      this.showTab('basic');
      return;
    }
    if (this.editingQuestionIndex !== null || this.qTitle.trim() || this.options.some(option => option.optionText.trim())) {
      this.showTab('questions');
      this.validationError = '還有題目未儲存。請先新增、更新或清除這題，再查看預覽。';
      return;
    }
    if (!this.questions.length) {
      this.showTab('questions');
      this.validationError = '請先新增至少一題。';
      return;
    }
    this.showTab('preview');
  }

  submitQuiz(publish: boolean): void {
    if (this.isLoading || !this.validateBasicDetails()) return;
    if (this.questions.length === 0) { this.validationError = '請至少建立一道題目'; return; }
    if (publish && !this.startDate) { this.validationError = '請設定開始日期'; return; }

    const payload: QuizRequest = {
      id: this.quizId,
      title: this.title.trim(),
      description: this.description.trim(),
      startDate: this.startDate,
      endDate: this.endDate,
      isPublished: publish,
      questions: this.questions
    };

    this.isLoading = true;

    if (this.quizId) {
      this.adminService.updateQuiz(payload).subscribe({
        next: res => {
          this.isLoading = false;
          if (!res.success) { this.validationError = res.message || '修改問卷失敗'; return; }
          this.router.navigate(['/admin/list']);
        },
        error: err => {
          this.isLoading = false;
          this.validationError = err.error?.message || '修改問卷失敗';
        }
      });
      return;
    }

    this.adminService.createQuiz(payload).subscribe({
      next: res => {
        this.isLoading = false;
        if (!res.success) { this.validationError = res.message || '建立問卷失敗'; return; }
        this.router.navigate(['/admin/list']);
      },
      error: err => {
        this.isLoading = false;
        this.validationError = err.error?.message || '建立問卷失敗';
      }
    });
  }
}
