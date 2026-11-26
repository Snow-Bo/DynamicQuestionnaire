import { ApplicationConfig, provideZoneChangeDetection } from '@angular/core';
import { provideRouter } from '@angular/router';
// 👇 1. 新增：匯入 HttpClient 與 Interceptor 所需的模組
import { provideHttpClient, withInterceptorsFromDi, HTTP_INTERCEPTORS } from '@angular/common/http';

import { routes } from './app.routes';
// 👇 2. 新增：匯入你寫好的 JwtInterceptor (請確認這個路徑有對應到你的檔案位置)
import { JwtInterceptor } from './core/interceptors/jwt.interceptor';

export const appConfig: ApplicationConfig = {
  providers: [
    provideZoneChangeDetection({ eventCoalescing: true }),
    provideRouter(routes),

    // 👇 3. 新增：啟用 HttpClient，並允許使用傳統的 Class-based Interceptor
    provideHttpClient(withInterceptorsFromDi()),

    // 👇 4. 新增：把 JwtInterceptor 註冊到全域，這樣每個 API 請求都會自動帶上 Token
    { provide: HTTP_INTERCEPTORS, useClass: JwtInterceptor, multi: true }
  ]
};
