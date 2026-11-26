import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  ApiResponse,
  Page,
  QuizResponseDto,
  QuizRequest,
  QuizDeleteRequest,
  QuizResponse,
  QuizStatisticsResponse
} from '../models/quiz.model';

@Injectable({
  providedIn: 'root'
})
export class AdminQuizService {
  private baseUrl = 'http://localhost:8080/api/admin/quiz';

  constructor(private http: HttpClient) {}

  getAdminQuizzes(
    title?: string,
    startDate?: string,
    endDate?: string,
    page = 0,
    size = 10
  ): Observable<ApiResponse<Page<QuizResponseDto>>> {
    let params = new HttpParams()
      .set('page', page)
      .set('size', size);

    if (title) params = params.set('title', title);
    if (startDate) params = params.set('startDate', startDate);
    if (endDate) params = params.set('endDate', endDate);

    return this.http.get<ApiResponse<Page<QuizResponseDto>>>(
      `${this.baseUrl}/list`,
      { params }
    );
  }

  getAdminQuizById(id: number): Observable<ApiResponse<QuizResponseDto>> {
    return this.http.get<ApiResponse<QuizResponseDto>>(`${this.baseUrl}/${id}`);
  }

  createQuiz(request: QuizRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/create`, request);
  }

  updateQuiz(request: QuizRequest): Observable<ApiResponse<void>> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/update`, request);
  }

  deleteQuiz(id: number): Observable<ApiResponse<void>> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`);
  }

  deleteQuizzesBatch(quizIds: number[]): Observable<ApiResponse<void>> {
    const body: QuizDeleteRequest = { quizIds };
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/batch`, { body });
  }

  getQuizResponses(id: number): Observable<ApiResponse<QuizResponse[]>> {
    return this.http.get<ApiResponse<QuizResponse[]>>(`${this.baseUrl}/${id}/responses`);
  }

  getQuizStatistics(id: number): Observable<ApiResponse<QuizStatisticsResponse>> {
    return this.http.get<ApiResponse<QuizStatisticsResponse>>(`${this.baseUrl}/${id}/statistics`);
  }
}
