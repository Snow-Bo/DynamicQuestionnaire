import { Routes } from '@angular/router';

import { LoginComponent } from './pages/login/login.component';
import { AdminQuizListComponent } from './pages/admin/quiz-list/quiz-list.component';
import { AdminQuizEditComponent } from './pages/admin/quiz-edit/quiz-edit.component';
import { FrontQuizListComponent } from './pages/front/quiz-list/quiz-list.component';
import { FrontQuizFillComponent } from './pages/front/quiz-fill/quiz-fill.component';

import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  // Default → 改成前台問卷列表
  { path: '', redirectTo: 'front/list', pathMatch: 'full' },

  // Login
  { path: 'login', component: LoginComponent },

  // Admin (受 AuthGuard 保護)
  { path: 'admin/list', component: AdminQuizListComponent, canActivate: [authGuard] },
  { path: 'admin/quiz/create', component: AdminQuizEditComponent, canActivate: [authGuard] },
  { path: 'admin/quiz/edit/:id', component: AdminQuizEditComponent, canActivate: [authGuard] },
  {
    path: 'admin/quiz/stat/:id',
    loadComponent: () => import('./pages/admin/quiz-stat/quiz-stat.component').then(m => m.AdminQuizStatComponent),
    canActivate: [authGuard]
  },

  // Front
  { path: 'front/list', component: FrontQuizListComponent },
  { path: 'front/quiz/:id', component: FrontQuizFillComponent },

  // 404
  { path: '**', redirectTo: 'front/list' }
];
