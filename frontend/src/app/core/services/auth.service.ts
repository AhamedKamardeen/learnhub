import { Injectable, signal, computed } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { LoginRequest, LoginResponse, RegisterRequest, Role, User } from '../models/user.model';

const TOKEN_KEY = 'learnhub_token';
const USER_KEY = 'learnhub_user';

interface StoredUser {
  userId: number;
  name: string;
  role: Role;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private baseUrl = `${environment.apiBaseUrl}/api/users`;

  // Signals so the navbar / guards can reactively read auth state
  private currentUserSignal = signal<StoredUser | null>(this.readStoredUser());
  currentUser = this.currentUserSignal.asReadonly();
  isLoggedIn = computed(() => this.currentUserSignal() !== null);
  isInstructor = computed(() => this.currentUserSignal()?.role === 'INSTRUCTOR');
  isAdmin = computed(() => this.currentUserSignal()?.role === 'ADMIN');

  constructor(private http: HttpClient) {}

  register(request: RegisterRequest): Observable<User> {
    return this.http.post<User>(`${this.baseUrl}/register`, request);
  }

  login(request: LoginRequest): Observable<LoginResponse> {
    return this.http.post<LoginResponse>(`${this.baseUrl}/login`, request).pipe(
      tap((res) => {
        localStorage.setItem(TOKEN_KEY, res.token);
        const stored: StoredUser = { userId: res.userId, name: res.name, role: res.role };
        localStorage.setItem(USER_KEY, JSON.stringify(stored));
        this.currentUserSignal.set(stored);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(TOKEN_KEY);
    localStorage.removeItem(USER_KEY);
    this.currentUserSignal.set(null);
  }

  getToken(): string | null {
    return localStorage.getItem(TOKEN_KEY);
  }

  getMyProfile(): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/me`);
  }

  private readStoredUser(): StoredUser | null {
    const raw = localStorage.getItem(USER_KEY);
    return raw ? JSON.parse(raw) : null;
  }
}
