import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ApiResponse,
  Page,
  QuizResponseDto,
  SubmitAnswersRequest,
  QuizStatisticsResponse
} from '../models/quiz.model';

@Injectable({
  providedIn: 'root'
})
export class FrontQuizService {
  private baseUrl = 'http://localhost:8080/api/front/quiz';

  constructor(private http: HttpClient) {}

  getFrontQuizzes(
    title?: string,
    startDate?: string,
    endDate?: string,
    page = 0,
    size = 10
  ): Observable<ApiResponse<Page<QuizResponseDto>>> {
    let params = new HttpParams().set('page', page).set('size', size);
    if (title) params = params.set('title', title);
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);

    return this.http.get<ApiResponse<Page<QuizResponseDto>>>(
      `${this.baseUrl}/list`,
      { params }
    );
  }

  getQuiz(quizId: number): Observable<ApiResponse<QuizResponseDto>> {
    return this.http.get<ApiResponse<QuizResponseDto>>(`${this.baseUrl}/${quizId}`);
  }

  submitAnswers(request: SubmitAnswersRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(
      `${this.baseUrl}/submit`,
      request
    );
  }

  getPublicStatistics(quizId: number): Observable<ApiResponse<QuizStatisticsResponse>> {
    return this.http.get<ApiResponse<QuizStatisticsResponse>>(
      `${this.baseUrl}/${quizId}/statistics`
    );
  }
}
