import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, tap } from 'rxjs';
import { AuthResponse, LoginRequest, RegisterRequest, User } from './auth.model';
import { toObservable } from '@angular/core/rxjs-interop';

@Injectable({
  providedIn: 'root'
})
export class AuthService {
  private readonly path = "/api/auth";
  private readonly JWT_TOKEN = 'JWT_TOKEN';
  private readonly USER_DATA = 'USER_DATA';
  private readonly ADMIN_EMAIL = 'admin@guerinshop.com';

  private currentUserSignal = signal<User | null>(null);
  public currentUser = this.currentUserSignal.asReadonly();

  private isAuthenticatedSignal = signal<boolean>(false);
  public isAuthenticated = this.isAuthenticatedSignal.asReadonly();

  public isAuthenticated$ = toObservable(this.isAuthenticatedSignal);

  constructor(private http: HttpClient) {
    this.loadTokenAndUserFromStorage();
  }

  register(registerRequest: RegisterRequest): Observable<User> {
    return this.http.post<User>(`${this.path}/account`, registerRequest);
  }

  login(loginRequest: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.path}/token`, loginRequest).pipe(
      tap(response => {
        this.storeToken(response.token);
        this.storeUserData(this.getUserFromToken(response.token));
        this.isAuthenticatedSignal.set(true);
      })
    );
  }

  logout(): void {
    localStorage.removeItem(this.JWT_TOKEN);
    localStorage.removeItem(this.USER_DATA);
    this.currentUserSignal.set(null);
    this.isAuthenticatedSignal.set(false);
  }

  isLoggedIn(): boolean {
    return !!this.getToken();
  }

  getToken(): string | null {
    return localStorage.getItem(this.JWT_TOKEN);
  }

  private storeToken(token: string): void {
    localStorage.setItem(this.JWT_TOKEN, token);
  }

  private storeUserData(user: User): void {
    localStorage.setItem(this.USER_DATA, JSON.stringify(user));
    this.currentUserSignal.set(user);
  }

  private loadTokenAndUserFromStorage(): void {
    const token = this.getToken();
    const userDataStr = localStorage.getItem(this.USER_DATA);

    if (token && userDataStr) {
      try {
        const userData = JSON.parse(userDataStr) as User;
        this.currentUserSignal.set(userData);
        this.isAuthenticatedSignal.set(true);
      } catch (e) {
        console.error('Error parsing user data:', e);
        this.logout();
      }
    }
  }

  private getUserFromToken(token: string): User {
    const tokenData = this.decodeToken(token);
    return {
      username: tokenData.sub,
      firstname: '',
      email: tokenData.sub
    };
  }

  private decodeToken(token: string): any {
    try {
      return JSON.parse(atob(token.split('.')[1]));
    } catch (e) {
      console.error('Error decoding token', e);
      return {};
    }
  }

  isAdmin(): boolean {
    const user = this.currentUserSignal();
    return !!user && user.email === this.ADMIN_EMAIL;
  }
}
