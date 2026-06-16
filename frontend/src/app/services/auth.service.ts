import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';

export interface LoginRequest {
  username: string;
  password_hash?: string; // note: field name in Dto is username and password
  password?: string;
}

export interface AuthResponse {
  accessToken: string;
  tokenType: string;
  userId: number;
  username: string;
  roles: string[];
}

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private apiUrl = 'http://localhost:8080/api/auth';
  
  // Use Angular Signals for reactive, high-performance state management
  currentUser = signal<AuthResponse | null>(null);

  constructor(private http: HttpClient) {
    this.loadSession();
  }

  login(credentials: { username: string; password?: string }): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.apiUrl}/login`, credentials).pipe(
      tap(response => this.saveSession(response))
    );
  }

  logout(): void {
    localStorage.removeItem('session');
    this.currentUser.set(null);
  }

  isLoggedIn(): boolean {
    return this.currentUser() !== null;
  }

  getToken(): string | null {
    const session = this.currentUser();
    return session ? session.accessToken : null;
  }

  getUserId(): number | null {
    const session = this.currentUser();
    return session ? session.userId : null;
  }

  getUsername(): string | null {
    const session = this.currentUser();
    return session ? session.username : null;
  }

  private saveSession(response: AuthResponse): void {
    localStorage.setItem('session', JSON.stringify(response));
    this.currentUser.set(response);
  }

  private loadSession(): void {
    const data = localStorage.getItem('session');
    if (data) {
      try {
        const session: AuthResponse = JSON.parse(data);
        this.currentUser.set(session);
      } catch (e) {
        localStorage.removeItem('session');
      }
    }
  }
}
