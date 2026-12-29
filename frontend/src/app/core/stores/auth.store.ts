import { computed, inject } from '@angular/core';
import { BrowserStorageService } from '@fototeka/core/services/browser-storage.service';
import {
  AuthApiService,
  AuthResponse,
  LoginRequest,
  ProfileRequest,
  RegisterRequest,
  UserApiService,
  UserResponse,
} from '@fototeka/data-access/user';
import { patchState, signalStore, withComputed, withMethods, withState } from '@ngrx/signals';
import { Observable, switchMap, tap } from 'rxjs';
import { CartStore } from './cart.store';

interface Session {
  token: string | null;
  user: UserResponse | null;
}

const SESSION_KEY = 'fototeka.session';
const SIGNED_OUT: Session = { token: null, user: null };

export const AuthStore = signalStore(
  { providedIn: 'root' },
  withState<Session>(() => inject(BrowserStorageService).read<Session>(SESSION_KEY) ?? SIGNED_OUT),
  withComputed(({ user }) => ({
    isSignedIn: computed(() => user() !== null),
    isManager: computed(() => user()?.role === 'MANAGER'),
  })),
  withMethods((store) => {
    const authApi = inject(AuthApiService);
    const userApi = inject(UserApiService);
    const cart = inject(CartStore);
    const storage = inject(BrowserStorageService);

    const setSession = (session: Session) => {
      patchState(store, session);
      storage.write(SESSION_KEY, session.token ? session : null);
    };
    /** What the customer picked as a guest moves to their account. */
    const start = (response: Observable<AuthResponse>) => response.pipe(tap(setSession), switchMap(() => cart.merge()));

    return {
      login: (request: LoginRequest) => start(authApi.login(request)),
      register: (request: RegisterRequest) => start(authApi.register(request)),
      updateProfile: (request: ProfileRequest) =>
        userApi.updateMe(request).pipe(tap((user) => setSession({ token: store.token(), user }))),
      clearSession: () => setSession(SIGNED_OUT),
      logout: () => {
        setSession(SIGNED_OUT);
        cart.load().subscribe();
      },
    };
  }),
);
