export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  number: number;
  size: number;
}

export type QuizStatus = 'DRAFT' | 'NOT_STARTED' | 'IN_PROGRESS' | 'ENDED';
export type QuestionType = 'SINGLE' | 'MULTI' | 'TEXT';

export interface UserResponse {
  id: number;
  name: string;
  phone: string;
  email: string;
  age?: number;
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface LoginResponse {
  token: string;
  user: UserResponse;
}

export interface UserRequest {
  name: string;
  phone: string;
  email: string;
  password: string;
  age?: number;
}

export interface OptionRequest {
  optionCode: string;
  optionText: string;
}

export interface QuestionRequest {
  questionNum: number;
  title: string;
  type: QuestionType;
  isRequired: boolean;
  options?: OptionRequest[];
}

export interface QuizRequest {
  id?: number;
  title: string;
  description: string;
  startDate: string;
  endDate: string;
  isPublished: boolean;
  questions: QuestionRequest[];
}

export interface QuizDeleteRequest {
  quizIds: number[];
}

export interface RespondentRequest {
  name: string;
  phone: string;
  email: string;
  age?: number;
}

export interface SingleAnswerRequest {
  questionId: number;
  selectedOptions?: number[];
  answerText?: string;
}

export interface SubmitAnswersRequest {
  quizId: number;
  user: RespondentRequest;
  answers: SingleAnswerRequest[];
}

export interface OptionResponse {
  id: number;
  optionCode: string;
  optionText: string;
}

export interface QuestionResponse {
  id: number;
  questionNum: number;
  title: string;
  type: QuestionType;
  isRequired: boolean;
  options: OptionResponse[];
}

export interface QuizResponseDto {
  id: number;
  title: string;
  description: string;
  startDate: string;
  endDate: string;
  isPublished: boolean;
  status: QuizStatus;
  questions?: QuestionResponse[];
  userId?: number;
  creatorId?: number;
  creatorName?: string;
  creatorEmail?: string;
}

export interface OptionStatDto {
  optionText: string;
  count: number;
  percentage: number;
}

export interface QuestionStatDto {
  questionId: number;
  questionNum: number;
  title: string;
  type: QuestionType;
  optionStats?: OptionStatDto[];
  textAnswers?: string[];
}

export interface QuizStatisticsResponse {
  quizId: number;
  title: string;
  totalRespondents: number;
  questionStats: QuestionStatDto[];
}

export interface QuizResponse {
  id: number;
  quizId: number;
  userEmail: string;
  userName: string;
  userPhone: string;
  userAge: number | null;
  submittedAt: string;
}
