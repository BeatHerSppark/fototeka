import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AuthResponse, LoginRequest, ProfileRequest, RegisterRequest, SubscribeRequest, UserResponse } from './interfaces';

@Injectable({ providedIn: 'root' })
export class AuthApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/auth';

  register(request: RegisterRequest): Observable<AuthResponse> {
    return this.#http.post<AuthResponse>(`${this.#path}/register`, request);
  }

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.#http.post<AuthResponse>(`${this.#path}/login`, request);
  }
}

@Injectable({ providedIn: 'root' })
export class UserApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/users';

  findMe(): Observable<UserResponse> {
    return this.#http.get<UserResponse>(`${this.#path}/me`);
  }

  updateMe(request: ProfileRequest): Observable<UserResponse> {
    return this.#http.put<UserResponse>(`${this.#path}/me`, request);
  }
}

@Injectable({ providedIn: 'root' })
export class SubscriberApiService {
  readonly #http = inject(HttpClient);
  readonly #path = '/api/subscribers';

  subscribe(request: SubscribeRequest): Observable<void> {
    return this.#http.post<void>(this.#path, request);
  }
}
