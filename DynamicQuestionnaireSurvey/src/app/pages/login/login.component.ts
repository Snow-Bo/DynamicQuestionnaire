import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterModule } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    RouterModule
  ],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.scss']
})
export class LoginComponent {
  isRegisterMode = false;

  email = '';
  password = '';
  name = '';
  phone = '';
  age?: number;

  errorMessage = '';
  successMessage = '';
  isLoading = false;

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  onSubmit(): void {
    if (this.isLoading) return;
    this.errorMessage = '';
    this.successMessage = '';

    if (!this.email.trim()) {
      this.errorMessage = this.isRegisterMode ? '請輸入電子信箱。' : '請輸入帳號或電子信箱。';
      return;
    }

    if (!this.password || this.password.length < 8 || this.password.length > 12) {
      this.errorMessage = '請輸入8至12個字的密碼';
      return;
    }

    if (this.isRegisterMode) {
      if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email.trim())) {
        this.errorMessage = '請輸入有效的電子信箱。';
        return;
      }
      if (this.age != null && (!Number.isInteger(this.age) || this.age < 1 || this.age > 150)) {
        this.errorMessage = '年齡請填寫 1 至 150 之間的整數，或留空。';
        return;
      }
      if (!this.name.trim()) {
        this.errorMessage = '請輸入姓名';
        return;
      }
      if (!this.phone.trim()) {
        this.errorMessage = '請輸入電話';
        return;
      }

      this.isLoading = true;
      this.authService.register({
        name: this.name.trim(),
        phone: this.phone.trim(),
        email: this.email.trim(),
        password: this.password,
        age: this.age
      }).subscribe({
        next: res => {
          this.isLoading = false;
          if (!res.success) {
            this.errorMessage = res.message || '註冊失敗，請再試一次。';
            return;
          }
          this.successMessage = '帳號已建立，請用同一個電子信箱登入。';
          this.isRegisterMode = false;
          this.password = '';
        },
        error: err => {
          this.isLoading = false;
          this.errorMessage = err.error?.message || '註冊失敗';
        }
      });
      return;
    }

    this.isLoading = true;
    this.authService.login({
      email: this.email.trim(),
      password: this.password
    }).subscribe({
      next: res => {
        this.isLoading = false;
        if (!res.success) {
          this.errorMessage = res.message || '登入失敗';
          return;
        }
        this.router.navigate(['/admin/list']);
      },
      error: err => {
        this.isLoading = false;
        this.errorMessage = err.status === 0 || err.status >= 500
          ? '目前無法連線到問卷服務，請稍後再試。'
          : '登入失敗，請確認帳號和密碼。';
      }
    });
  }

  toggleMode(): void {
    this.isRegisterMode = !this.isRegisterMode;
    this.errorMessage = '';
    this.successMessage = '';
    this.password = '';
  }
}
